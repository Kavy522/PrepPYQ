import 'dart:convert';
import 'package:http/http.dart' as http;
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:preppyq_flutter/core/models/subject.dart';
import 'package:preppyq_flutter/core/models/chapter.dart';
import 'package:preppyq_flutter/core/models/quiz_session.dart';
import 'package:preppyq_flutter/core/models/auth_response.dart';
import 'package:preppyq_flutter/core/models/user_stats.dart';

final apiServiceProvider = Provider((ref) => ApiService());

class ApiService {
  static const String baseUrl = 'http://localhost:8080/api/v1';

  Map<String, String> _getHeaders(String? token) {
    final headers = {'Content-Type': 'application/json'};
    if (token != null) {
      headers['Authorization'] = 'Bearer $token';
    }
    return headers;
  }

  // Auth Methods
  Future<String> sendOtp(String mobile) async {
    final response = await http.post(
      Uri.parse('$baseUrl/auth/otp/send'),
      headers: {'Content-Type': 'application/json'},
      body: json.encode({'mobile': mobile}),
    );
    
    final data = json.decode(response.body);
    if (response.statusCode == 200 && data['success'] == true) {
      return data['data'];
    } else {
      throw Exception(data['message'] ?? 'Failed to send OTP');
    }
  }

  Future<AuthResponse> verifyOtp(String mobile, String otp, String sessionId) async {
    final response = await http.post(
      Uri.parse('$baseUrl/auth/otp/verify'),
      headers: {'Content-Type': 'application/json'},
      body: json.encode({
        'mobile': mobile,
        'otp': otp,
        'sessionId': sessionId,
      }),
    );
    
    final data = json.decode(response.body);
    if (response.statusCode == 200 && data['success'] == true) {
      return AuthResponse.fromJson(data['data']);
    } else {
      throw Exception(data['message'] ?? 'Failed to verify OTP');
    }
  }

  Future<UserStats> getUserStats(String? token) async {
    final response = await http.get(
      Uri.parse('$baseUrl/quizzes/sessions/stats'),
      headers: _getHeaders(token),
    );
    if (response.statusCode == 200) {
      return UserStats.fromJson(json.decode(response.body));
    } else {
      throw Exception('Failed to load user stats');
    }
  }

  // Subjects & Chapters
  Future<List<Subject>> getSubjects(String? token) async {
    final response = await http.get(
      Uri.parse('$baseUrl/subjects'),
      headers: _getHeaders(token),
    );
    if (response.statusCode == 200) {
      List<dynamic> data = json.decode(response.body);
      return data.map((json) => Subject.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load subjects');
    }
  }

  Future<List<Chapter>> getChapters(int subjectId, String? token) async {
    final response = await http.get(
      Uri.parse('$baseUrl/subjects/$subjectId/chapters'),
      headers: _getHeaders(token),
    );
    if (response.statusCode == 200) {
      List<dynamic> data = json.decode(response.body);
      return data.map((json) => Chapter.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load chapters');
    }
  }

  Future<QuizSession> startQuizSession({
    int? userId,
    int? subjectId,
    int? chapterId,
    int? questionCount,
    String? token,
  }) async {
    final response = await http.post(
      Uri.parse('$baseUrl/quizzes/sessions'),
      headers: _getHeaders(token),
      body: json.encode({
        'userId': userId,
        'subjectId': subjectId,
        'chapterId': chapterId,
        'questionCount': questionCount ?? 10,
      }),
    );
    if (response.statusCode == 200 || response.statusCode == 201) {
      return QuizSession.fromJson(json.decode(response.body));
    } else {
      throw Exception('Failed to start quiz session');
    }
  }

  Future<QuizAnswerResponse> submitQuizAnswer(
    String sessionId,
    int questionId,
    int selectedOptionId,
    String? token,
  ) async {
    final response = await http.post(
      Uri.parse('$baseUrl/quizzes/sessions/$sessionId/answers'),
      headers: _getHeaders(token),
      body: json.encode({
        'questionId': questionId,
        'selectedOptionId': selectedOptionId,
      }),
    );
    if (response.statusCode == 200) {
      return QuizAnswerResponse.fromJson(json.decode(response.body));
    } else {
      throw Exception('Failed to submit answer');
    }
  }

  Future<Map<String, dynamic>> completeQuizSession(String sessionId, String? token) async {
    final response = await http.post(
      Uri.parse('$baseUrl/quizzes/sessions/$sessionId/complete'),
      headers: _getHeaders(token),
    );
    if (response.statusCode == 200) {
      return json.decode(response.body);
    } else {
      throw Exception('Failed to complete quiz session');
    }
  }
}
