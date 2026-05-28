import Foundation
import AVFoundation
import MediaPlayer

@objc public class MediaSession: NSObject {
    private var currentPlaybackState: MediaSessionPlayback = .None
    private var durationSec: Double?
    private var nowPlaying: [String: Any] = [:]
    private var playbackRate: Double = 1.0
    private let plugin: MediaSessionPlugin
    private var positionInSec: Double = 0.0
    private var registeredActions = Set<MediaSessionAction>()
    private let remoteCommandCenter = MPRemoteCommandCenter.shared()
    private var seekBackwardOffset: Int = 10
    private var seekForwardOffset: Int = 10
    private var targetsAttached = Set<MediaSessionAction>()

    init(plugin: MediaSessionPlugin) {
        self.plugin = plugin
    }

    @objc func registerActionHandler(_ options: RegisterActionHandlerOptions, completion: @escaping (Error?) -> Void) {
        let action = options.action
        registeredActions.insert(action)
        attachTargetIfNeeded(for: action)
        updateCommandEnablement()
        completion(nil)
    }

    @objc func setMetadata(_ options: SetMetadataOptions, completion: @escaping (Error?) -> Void) {
        nowPlaying[MPMediaItemPropertyAlbumTitle] = options.album
        nowPlaying[MPMediaItemPropertyArtist] = options.artist
        nowPlaying[MPMediaItemPropertyTitle] = options.title

        if let first = options.artwork.first, let url = URL(string: first.src), let data = try? Data(contentsOf: url), let image = UIImage(data: data) {
            let artwork = MPMediaItemArtwork(boundsSize: image.size) { _ in image }
            nowPlaying[MPMediaItemPropertyArtwork] = artwork
        }

        if let durationSec = durationSec, durationSec > 0 {
            nowPlaying[MPMediaItemPropertyPlaybackDuration] = durationSec
        }

        publishNowPlayingInfo()
        completion(nil)
    }

    @objc func setPlaybackState(_ options: SetPlaybackStateOptions, completion: @escaping (Error?) -> Void) {
        currentPlaybackState = options.playbackState
        publishNowPlayingInfo()
        completion(nil)
    }

    @objc func setSeekOffset(_ options: SetSeekOffsetOptions, completion: @escaping (Error?) -> Void) {
        if let backward = options.seekBackwardOffset {
            seekBackwardOffset = backward
        }
        if let forward = options.seekForwardOffset {
            seekForwardOffset = forward
        }
        updateCommandEnablement()
        completion(nil)
    }

    @objc func setPositionState(_ options: SetPositionStateOptions, completion: @escaping (Error?) -> Void) {
        durationSec = options.duration
        playbackRate = options.playbackRate
        positionInSec = options.position
        updateCommandEnablement()
        publishNowPlayingInfo()
        completion(nil)
    }

    @objc func unregisterActionHandler(_ options: RegisterActionHandlerOptions, completion: @escaping (Error?) -> Void) {
        let action = options.action
        registeredActions.remove(action)
        detachTargetIfPresent(for: action)
        updateCommandEnablement()
        completion(nil)
    }

    private func attachTargetIfNeeded(for action: MediaSessionAction) {
        guard !targetsAttached.contains(action) else {
            return
        }
        targetsAttached.insert(action)

        switch action {
        case .Play:
            remoteCommandCenter.playCommand.addTarget(self.plugin, action: #selector(plugin.handlePlay(_:)))
        case .Pause:
            remoteCommandCenter.pauseCommand.addTarget(self.plugin, action: #selector(plugin.handlePause(_:)))
        case .Stop:
            remoteCommandCenter.stopCommand.addTarget(self.plugin, action: #selector(plugin.handleStop(_:)))
        case .NextTrack:
            remoteCommandCenter.nextTrackCommand.addTarget(self.plugin, action: #selector(plugin.handleNext(_:)))
        case .PreviousTrack:
            remoteCommandCenter.previousTrackCommand.addTarget(self.plugin, action: #selector(plugin.handlePrevious(_:)))
        case .SeekTo:
            remoteCommandCenter.changePlaybackPositionCommand.addTarget(self.plugin, action: #selector(plugin.handleSeekTo(_:)))
        case .SeekForward:
            remoteCommandCenter.skipForwardCommand.addTarget(self.plugin, action: #selector(plugin.handleSkipForward(_:)))
            remoteCommandCenter.seekForwardCommand.addTarget(self.plugin, action: #selector(plugin.handleSeekForward(_:)))
        case .SeekBackward:
            remoteCommandCenter.skipBackwardCommand.addTarget(self.plugin, action: #selector(plugin.handleSkipBackward(_:)))
            remoteCommandCenter.seekBackwardCommand.addTarget(self.plugin, action: #selector(plugin.handleSeekBackward(_:)))
        }
    }

    private func detachTargetIfPresent(for action: MediaSessionAction) {
        guard targetsAttached.contains(action) else { return }
        targetsAttached.remove(action)

        switch action {
        case .Play:
            remoteCommandCenter.playCommand.removeTarget(self.plugin)
        case .Pause:
            remoteCommandCenter.pauseCommand.removeTarget(self.plugin)
        case .Stop:
            remoteCommandCenter.stopCommand.removeTarget(self.plugin)
        case .NextTrack:
            remoteCommandCenter.nextTrackCommand.removeTarget(self.plugin)
        case .PreviousTrack:
            remoteCommandCenter.previousTrackCommand.removeTarget(self.plugin)
        case .SeekTo:
            remoteCommandCenter.changePlaybackPositionCommand.removeTarget(self.plugin)
        case .SeekForward:
            remoteCommandCenter.skipForwardCommand.removeTarget(self.plugin)
            remoteCommandCenter.seekForwardCommand.removeTarget(self.plugin)
        case .SeekBackward:
            remoteCommandCenter.skipBackwardCommand.removeTarget(self.plugin)
            remoteCommandCenter.seekBackwardCommand.removeTarget(self.plugin)
        }
    }

    private func updateCommandEnablement() {
        // Play / Pause / Stop
        remoteCommandCenter.playCommand.isEnabled = registeredActions.contains(.Play)
        remoteCommandCenter.pauseCommand.isEnabled = registeredActions.contains(.Pause)
        remoteCommandCenter.stopCommand.isEnabled = registeredActions.contains(.Stop)

        // Next / Previous
        remoteCommandCenter.nextTrackCommand.isEnabled = registeredActions.contains(.NextTrack)
        remoteCommandCenter.previousTrackCommand.isEnabled = registeredActions.contains(.PreviousTrack)

        // Seek to (scrub bar / Siri "scrub to")
        let hasDuration = (durationSec ?? 0) > 0
        remoteCommandCenter.changePlaybackPositionCommand.isEnabled = registeredActions.contains(.SeekTo) && hasDuration

        // Skip intervals (+/- fixed seconds)
        let hasFF = registeredActions.contains(.SeekForward)
        let hasRW = registeredActions.contains(.SeekBackward)

        remoteCommandCenter.skipForwardCommand.isEnabled = hasFF
        remoteCommandCenter.skipBackwardCommand.isEnabled = hasRW
        remoteCommandCenter.skipForwardCommand.preferredIntervals = [NSNumber(value: seekForwardOffset)]
        remoteCommandCenter.skipBackwardCommand.preferredIntervals = [NSNumber(value: seekBackwardOffset)]

        // Press-and-hold seeking (begin/end events)
        remoteCommandCenter.seekForwardCommand.isEnabled = hasFF
        remoteCommandCenter.seekBackwardCommand.isEnabled = hasRW
    }

    private func publishNowPlayingInfo() {
        if let duration = durationSec, duration > 0 {
            nowPlaying[MPMediaItemPropertyPlaybackDuration] = duration
        } else {
            nowPlaying.removeValue(forKey: MPMediaItemPropertyPlaybackDuration)
        }

        switch currentPlaybackState {
        case .Paused, .None:
            nowPlaying[MPNowPlayingInfoPropertyPlaybackRate] = 0.0
        case .Playing:
            nowPlaying[MPNowPlayingInfoPropertyPlaybackRate] = playbackRate
        }

        nowPlaying[MPNowPlayingInfoPropertyElapsedPlaybackTime] = positionInSec
        nowPlaying[MPNowPlayingInfoPropertyDefaultPlaybackRate] = 1.0

        DispatchQueue.main.async {
            MPNowPlayingInfoCenter.default().nowPlayingInfo = self.nowPlaying
        }
    }
}
