enum MediaSessionAction: String, CaseIterable {
    case Play = "PLAY"
    case Pause = "PAUSE"
    case Stop = "STOP"
    case NextTrack = "NEXT_TRACK"
    case PreviousTrack = "PREVIOUS_TRACK"
    case SeekTo = "SEEK_TO"
    case SeekForward = "SEEK_FORWARD"
    case SeekBackward = "SEEK_BACKWARD"
}
