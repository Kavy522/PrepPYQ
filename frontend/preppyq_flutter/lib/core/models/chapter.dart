class Chapter {
  final int id;
  final int subjectId;
  final String name;
  final int displayOrder;
  final int? questionCount;
  final String? yearRange;

  Chapter({
    required this.id,
    required this.subjectId,
    required this.name,
    required this.displayOrder,
    this.questionCount,
    this.yearRange,
  });

  factory Chapter.fromJson(Map<String, dynamic> json) {
    return Chapter(
      id: json['id'],
      subjectId: json['subjectId'],
      name: json['name'],
      displayOrder: json['displayOrder'],
      questionCount: json['questionCount'],
      yearRange: json['yearRange'],
    );
  }
}
