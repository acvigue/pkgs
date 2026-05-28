import Foundation
import AVFoundation

@objc public class AudioPlayer: NSObject {
    private let plugin: AudioPlayerPlugin
    private var player: AVPlayer?
    private var playerItem: AVPlayerItem?
    private var playerLooper: AVPlayerLooper?
    private var queuePlayer: AVQueuePlayer?
    private var statusObserver: NSKeyValueObservation?
    private var itemEndObserver: NSObjectProtocol?

    private var pendingCompletion: ((_ error: Error?) -> Void)?
    private var shouldLoop: Bool = false

    init(plugin: AudioPlayerPlugin) {
        self.plugin = plugin
    }

    deinit {
        cleanupObservers()
    }

    func getDuration(completion: @escaping (Result?, Error?) -> Void) {
        if let item = playerItem {
            let duration = item.duration
            if duration.isIndefinite || !duration.isNumeric {
                completion(GetDurationResult(duration: 0), nil)
                return
            }
            let durationMs = millisecondsFromCMTime(duration)
            completion(GetDurationResult(duration: durationMs), nil)
            return
        }
        completion(GetDurationResult(duration: 0), nil)
    }

    func getCurrentPosition(completion: @escaping (Result?, Error?) -> Void) {
        if let p = player {
            let time = p.currentTime()
            let positionMs = millisecondsFromCMTime(time)
            completion(GetCurrentPosition(position: positionMs), nil)
            return
        }
        completion(GetCurrentPosition(position: 0), nil)
    }

    @objc public func isPlaying(completion: @escaping (Result?, Error?) -> Void) {
        let isPlaying = (player?.rate ?? 0.0) > 0.0
        completion(IsPlayingResult(isPlaying: isPlaying), nil)
    }

    @objc public func pause(completion: @escaping (_ error: Error?) -> Void) {
        player?.pause()
        completion(nil)
    }

    @objc public func play(_ options: PlayOptions, completion: @escaping (_ error: Error?) -> Void) {
        let loop = options.loop
        let position = options.position
        let rate = options.rate
        let uri = options.uri
        let volume = options.volume

        do {
            try configureSession()
        } catch {
            completion(error)
            return
        }

        // Clean up any existing player
        cleanupPlayer()

        // Create player item and player
        let item = AVPlayerItem(url: uri)
        item.audioTimePitchAlgorithm = .timeDomain
        self.playerItem = item
        self.shouldLoop = loop

        // Create appropriate player based on loop requirement
        let newPlayer: AVPlayer
        if loop {
            let queue = AVQueuePlayer(playerItem: item)
            self.queuePlayer = queue
            self.player = queue

            // Set up looper for infinite playback
            self.playerLooper = AVPlayerLooper(player: queue, templateItem: item)

            newPlayer = queue
        } else {
            let singlePlayer = AVPlayer(playerItem: item)
            self.player = singlePlayer
            newPlayer = singlePlayer
        }

        // Set volume if specified
        if let volume = volume {
            newPlayer.volume = volume
        }

        // Store completion handler
        self.pendingCompletion = completion

        // Observe player item status
        statusObserver = item.observe(\.status, options: [.new]) { [weak self] item, _ in
            guard let self = self else { return }

            switch item.status {
            case .readyToPlay:
                // Seek to position if specified
                if let position = position {
                    let cmTime = self.cmTimeFromMilliseconds(Double(position))
                    newPlayer.seek(to: cmTime, toleranceBefore: .zero, toleranceAfter: .zero) { _ in
                        newPlayer.rate = rate // Setting rate starts playback
                        if let completion = self.pendingCompletion {
                            completion(nil)
                            self.pendingCompletion = nil
                        }
                    }
                } else {
                    newPlayer.rate = rate // Setting rate starts playback
                    if let completion = self.pendingCompletion {
                        completion(nil)
                        self.pendingCompletion = nil
                    }
                }
            case .failed:
                if let error = item.error {
                    if let completion = self.pendingCompletion {
                        completion(error)
                        self.pendingCompletion = nil
                    }
                }
            default:
                break
            }
        }

        // Observe playback completion (only for non-looping playback)
        if !loop {
            itemEndObserver = NotificationCenter.default.addObserver(
                forName: .AVPlayerItemDidPlayToEndTime,
                object: item,
                queue: .main
            ) { [weak self] _ in
                self?.plugin.notifyStopListeners()
            }
        }
    }

    @objc public func resume(completion: @escaping (_ error: Error?) -> Void) {
        player?.play()
        completion(nil)
    }

    @objc public func seekTo(_ options: SeekToOptions, completion: @escaping (_ error: Error?) -> Void) {
        guard let player = player else {
            completion(nil)
            return
        }

        guard playerItem?.status == .readyToPlay else {
            completion(CustomError.playerNotReady)
            return
        }

        let cmTime = CMTime(seconds: options.position, preferredTimescale: CMTimeScale(NSEC_PER_SEC))
        player.seek(to: cmTime, toleranceBefore: .zero, toleranceAfter: .zero) { _ in
            completion(nil)
        }
    }

    @objc public func setRate(_ options: SetRateOptions, completion: @escaping (_ error: Error?) -> Void) {
        player?.rate = options.rate
        completion(nil)
    }

    @objc public func setVolume(_ options: SetVolumeOptions, completion: @escaping (_ error: Error?) -> Void) {
        player?.volume = options.volume
        completion(nil)
    }

    @objc public func stop(_ options: StopOptions, completion: @escaping (_ error: Error?) -> Void) throws {
        if let p = player {
            p.pause()
            p.seek(to: .zero)
        }
        cleanupPlayer()
        if options.deactivateAudioSession {
            try deactivateSessionIfNeeded()
        }
        completion(nil)
    }

    private func configureSession() throws {
        let session = AVAudioSession.sharedInstance()
        try session.setCategory(.playback, mode: .default, options: [])
        try session.setActive(true, options: [])
    }

    private func deactivateSessionIfNeeded() throws {
        let session = AVAudioSession.sharedInstance()
        try session.setActive(false, options: [.notifyOthersOnDeactivation])
    }

    private func cleanupObservers() {
        statusObserver?.invalidate()
        statusObserver = nil

        if let observer = itemEndObserver {
            NotificationCenter.default.removeObserver(observer)
            itemEndObserver = nil
        }

        pendingCompletion = nil
    }

    private func cleanupPlayer() {
        cleanupObservers()
        playerLooper?.disableLooping()
        playerLooper = nil
        player = nil
        queuePlayer = nil
        playerItem = nil
    }

    // MARK: - CMTime Conversion Helpers

    private func cmTimeFromMilliseconds(_ ms: Double) -> CMTime {
        return CMTime(seconds: ms / 1000.0, preferredTimescale: CMTimeScale(NSEC_PER_SEC))
    }

    private func millisecondsFromCMTime(_ time: CMTime) -> Double {
        return CMTimeGetSeconds(time) * 1000.0
    }
}
