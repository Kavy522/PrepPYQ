class Subject {
  final int id;
  final String name;
  final int displayOrder;
  final int? questionCount;

  Subject({
    required this.id,
    required this.name,
    required this.displayOrder,
    this.questionCount,
  });

  factory Subject.fromJson(Map<String, dynamic> json) {
    return Subject(
      id: json['id'],
      name: json['name'],
      displayOrder: json['displayOrder'],
      questionCount: json['questionCount'],
    );
  }
}
