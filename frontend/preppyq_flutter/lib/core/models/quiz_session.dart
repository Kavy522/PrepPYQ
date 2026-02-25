import 'question.dart';

class QuizSession {
  final String id;
  final int subjectId;
  final int? chapterId;
  final String? chapterName;
  final int questionCount;
  final int answeredCount;
  final int correctCount;
  final String status;
  final List<Question> questions;

  QuizSession({
    required this.id,
    required this.subjectId,
    this.chapterId,
    this.chapterName,
    required this.questionCount,
    required this.answeredCount,
    required this.correctCount,
    required this.status,
    required this.questions,
  });

  factory QuizSession.fromJson(Map<String, dynamic> json) {
    return QuizSession(
      id: json['id'].toString(),
      subjectId: json['subjectId'],
      chapterId: json['chapterId'],
      chapterName: json['chapterName'],
      questionCount: json['questionCount'],
      answeredCount: json['answeredCount'] ?? 0,
      correctCount: json['correctCount'] ?? 0,
      status: json['status'] ?? 'ACTIVE',
      questions: (json['questions'] as List? ?? [])
          .map((q) => Question.fromJson(q))
          .toList(),
    );
  }
}

class QuizAnswerResponse {
  final bool correct;
  final int correctOptionId;
  final String? explanation;
  final int answeredCount;
  final int correctCount;

  QuizAnswerResponse({
    required this.correct,
    required this.correctOptionId,
    this.explanation,
    required this.answeredCount,
    required this.correctCount,
  });

  factory QuizAnswerResponse.fromJson(Map<String, dynamic> json) {
    return QuizAnswerResponse(
      correct: json['correct'],
      correctOptionId: json['correctOptionId'],
      explanation: json['explanation'],
      answeredCount: json['answeredCount'],
      correctCount: json['correctCount'],
    );
  }
}
