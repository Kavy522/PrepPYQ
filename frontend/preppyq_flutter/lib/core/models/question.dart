class Question {
  final int id;
  final String text;
  final String? type;
  final String? difficulty;
  final int? year;
  final List<McqOption> options;

  Question({
    required this.id,
    required this.text,
    this.type,
    this.difficulty,
    this.year,
    required this.options,
  });

  factory Question.fromJson(Map<String, dynamic> json) {
    return Question(
      id: json['id'],
      text: json['questionText'] ?? json['text'] ?? '',
      type: json['type'],
      difficulty: json['difficulty'],
      year: json['year'],
      options: (json['options'] as List? ?? [])
          .map((o) => McqOption.fromJson(o))
          .toList(),
    );
  }
}

class McqOption {
  final int id;
  final String text;

  McqOption({required this.id, required this.text});

  factory McqOption.fromJson(Map<String, dynamic> json) {
    return McqOption(
      id: json['id'],
      text: json['optionText'] ?? json['text'] ?? '',
    );
  }
}
