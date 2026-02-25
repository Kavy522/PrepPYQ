import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:preppyq_flutter/core/api/api_service.dart';
import 'package:preppyq_flutter/core/models/quiz_session.dart';
import 'package:preppyq_flutter/features/auth/presentation/auth_provider.dart';

class QuizState {
  final QuizSession? session;
  final int currentIndex;
  final bool isLoading;
  final String? error;
  final QuizAnswerResponse? lastAnswerResponse;
  final bool isShowingFeedback;
  final int? selectedOptionId;
  final bool isCompleted;

  QuizState({
    this.session,
    this.currentIndex = 0,
    this.isLoading = false,
    this.error,
    this.lastAnswerResponse,
    this.isShowingFeedback = false,
    this.selectedOptionId,
    this.isCompleted = false,
  });

  QuizState copyWith({
    QuizSession? session,
    int? currentIndex,
    bool? isLoading,
    String? error,
    QuizAnswerResponse? lastAnswerResponse,
    bool? isShowingFeedback,
    int? selectedOptionId,
    bool? isCompleted,
  }) {
    return QuizState(
      session: session ?? this.session,
      currentIndex: currentIndex ?? this.currentIndex,
      isLoading: isLoading ?? this.isLoading,
      error: error,
      lastAnswerResponse: lastAnswerResponse ?? this.lastAnswerResponse,
      isShowingFeedback: isShowingFeedback ?? this.isShowingFeedback,
      selectedOptionId: selectedOptionId ?? this.selectedOptionId,
      isCompleted: isCompleted ?? this.isCompleted,
    );
  }
}

class QuizNotifier extends StateNotifier<QuizState> {
  final ApiService _apiService;
  final String? _token;

  QuizNotifier(this._apiService, this._token) : super(QuizState());

  Future<void> startSession({int? subjectId, int? chapterId}) async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final session = await _apiService.startQuizSession(
        subjectId: subjectId,
        chapterId: chapterId,
        token: _token,
      );
      state = state.copyWith(session: session, isLoading: false, currentIndex: 0, isCompleted: false);
    } catch (e) {
      state = state.copyWith(isLoading: false, error: e.toString());
    }
  }

  Future<void> submitAnswer(int selectedOptionId) async {
    if (state.session == null || state.isShowingFeedback) return;

    final question = state.session!.questions[state.currentIndex];
    state = state.copyWith(isLoading: true, selectedOptionId: selectedOptionId);
    
    try {
      final response = await _apiService.submitQuizAnswer(
        state.session!.id,
        question.id,
        selectedOptionId,
        _token,
      );
      state = state.copyWith(
        isLoading: false,
        lastAnswerResponse: response,
        isShowingFeedback: true,
      );
    } catch (e) {
      state = state.copyWith(isLoading: false, error: e.toString());
    }
  }

  void nextQuestion() {
    if (state.session == null) return;
    
    if (state.currentIndex < state.session!.questions.length - 1) {
      state = state.copyWith(
        currentIndex: state.currentIndex + 1,
        isShowingFeedback: false,
        lastAnswerResponse: null,
        selectedOptionId: null,
      );
    } else {
      _completeQuiz();
    }
  }

  Future<void> _completeQuiz() async {
    if (state.session == null) return;
    state = state.copyWith(isLoading: true);
    try {
      await _apiService.completeQuizSession(state.session!.id, _token);
      state = state.copyWith(isLoading: false, isCompleted: true);
    } catch (e) {
      state = state.copyWith(isLoading: false, error: e.toString());
    }
  }
}

final quizProvider = StateNotifierProvider<QuizNotifier, QuizState>((ref) {
  final apiService = ref.watch(apiServiceProvider);
  final token = ref.watch(authProvider).token;
  return QuizNotifier(apiService, token);
});
