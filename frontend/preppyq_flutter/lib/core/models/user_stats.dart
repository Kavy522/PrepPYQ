class UserStats {
  final int streakDays;
  final int totalSolved;
  final double overallAccuracy;
  final ActiveSession? activeSession;

  UserStats({
    required this.streakDays,
    required this.totalSolved,
    required this.overallAccuracy,
    this.activeSession,
  });

  factory UserStats.fromJson(Map<String, dynamic> json) {
    return UserStats(
      streakDays: json['streakDays'] ?? 0,
      totalSolved: json['totalSolved'] ?? 0,
      overallAccuracy: (json['overallAccuracy'] ?? 0.0).toDouble(),
      activeSession: json['activeSession'] != null 
          ? ActiveSession.fromJson(json['activeSession']) 
          : null,
    );
  }
}

class ActiveSession {
  final int sessionId;
  final String chapterName;
  final int currentQuestionIndex;
  final int totalQuestions;

  ActiveSession({
    required this.sessionId,
    required this.chapterName,
    required this.currentQuestionIndex,
    required this.totalQuestions,
  });

  factory ActiveSession.fromJson(Map<String, dynamic> json) {
    return ActiveSession(
      sessionId: json['sessionId'],
      chapterName: json['chapterName'],
      currentQuestionIndex: json['currentQuestionIndex'],
      totalQuestions: json['totalQuestions'],
    );
  }
}
