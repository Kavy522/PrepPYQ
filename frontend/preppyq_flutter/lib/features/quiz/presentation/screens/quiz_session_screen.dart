import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:preppyq_flutter/core/theme/app_theme.dart';
import 'package:preppyq_flutter/core/models/question.dart';
import 'package:preppyq_flutter/features/quiz/presentation/providers/quiz_provider.dart';

class QuizSessionScreen extends ConsumerWidget {
  const QuizSessionScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final quizState = ref.watch(quizProvider);
    final quizNotifier = ref.read(quizProvider.notifier);

    if (quizState.session == null) {
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }

    if (quizState.isCompleted) {
      WidgetsBinding.instance.addPostFrameCallback((_) {
        Navigator.of(context).pushReplacementNamed('/quiz-results');
      });
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }

    final question = quizState.session!.questions[quizState.currentIndex];
    final progress = (quizState.currentIndex + 1) / quizState.session!.questions.length;

    return Scaffold(
      backgroundColor: AppTheme.backgroundColor,
      appBar: AppBar(
        backgroundColor: AppTheme.backgroundColor,
        elevation: 0,
        leading: IconButton(
          icon: const Icon(Icons.close, color: AppTheme.textSecondaryColor),
          onPressed: () => Navigator.of(context).pop(),
        ),
        title: Text(
          quizState.session!.chapterName ?? 'Quiz — Mixed',
          style: const TextStyle(
            color: AppTheme.textPrimaryColor,
            fontSize: 16,
            fontWeight: FontWeight.bold,
          ),
        ),
        centerTitle: true,
      ),
      body: Column(
        children: [
          LinearProgressIndicator(
            value: progress,
            backgroundColor: Colors.indigo.shade50,
            valueColor: const AlwaysStoppedAnimation<Color>(AppTheme.primaryColor),
            minHeight: 4,
          ),
          Expanded(
            child: SingleChildScrollView(
              padding: const EdgeInsets.all(24),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text(
                        'Question ${quizState.currentIndex + 1} of ${quizState.session!.questions.length}',
                        style: const TextStyle(
                          color: AppTheme.textSecondaryColor,
                          fontWeight: FontWeight.bold,
                          fontSize: 14,
                        ),
                      ),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
                        decoration: BoxDecoration(
                          color: const Color(0xFFFFF8E1),
                          borderRadius: BorderRadius.circular(16),
                          border: Border.all(color: const Color(0xFFFFECB3)),
                        ),
                        child: Row(
                          children: [
                            const Icon(Icons.equalizer, color: Colors.orange, size: 14),
                            const SizedBox(width: 4),
                            Text(
                              question.difficulty ?? 'Normal',
                              style: const TextStyle(
                                color: Colors.orange,
                                fontSize: 11,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 24),
                  Container(
                    width: double.infinity,
                    padding: const EdgeInsets.all(24),
                    decoration: BoxDecoration(
                      color: Colors.white,
                      borderRadius: BorderRadius.circular(16),
                      boxShadow: [
                        BoxShadow(
                          color: Colors.black.withOpacity(0.05),
                          blurRadius: 10,
                          offset: const Offset(0, 4),
                        ),
                      ],
                    ),
                    child: Text(
                      question.text,
                      style: const TextStyle(
                        fontSize: 16,
                        height: 1.6,
                        color: AppTheme.textPrimaryColor,
                      ),
                    ),
                  ),
                  const SizedBox(height: 24),
                  ...question.options.asMap().entries.map((entry) {
                    final index = entry.key;
                    final option = entry.value;
                    final label = String.fromCharCode(65 + index);
                    
                    return Padding(
                      padding: const EdgeInsets.only(bottom: 16),
                      child: _buildOptionButton(
                        label: label,
                        option: option,
                        quizState: quizState,
                        onTap: () => quizNotifier.submitAnswer(option.id),
                      ),
                    );
                  }).toList(),
                  if (quizState.isShowingFeedback) ...[
                    const SizedBox(height: 24),
                    _buildExplanation(quizState.lastAnswerResponse?.explanation ?? ''),
                  ],
                ],
              ),
            ),
          ),
          if (quizState.isShowingFeedback)
            Container(
              padding: const EdgeInsets.all(24),
              decoration: const BoxDecoration(
                color: Colors.white,
                border: Border(top: BorderSide(color: Color(0xFFF1F1F1))),
              ),
              child: SizedBox(
                width: double.infinity,
                height: 52,
                child: ElevatedButton(
                  onPressed: () => quizNotifier.nextQuestion(),
                  style: ElevatedButton.styleFrom(
                    backgroundColor: AppTheme.correctGreen,
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: const [
                      Text('Next Question'),
                      SizedBox(width: 8),
                      Icon(Icons.arrow_forward, size: 20),
                    ],
                  ),
                ),
              ),
            )
          else
            Padding(
              padding: const EdgeInsets.all(24),
              child: Align(
                alignment: Alignment.centerRight,
                child: TextButton(
                  onPressed: () => quizNotifier.nextQuestion(),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: const [
                      Text(
                        'Skip',
                        style: TextStyle(
                          color: AppTheme.textSecondaryColor,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      SizedBox(width: 4),
                      Icon(Icons.arrow_forward, color: AppTheme.textSecondaryColor, size: 18),
                    ],
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }

  Widget _buildOptionButton({
    required String label,
    required McqOption option,
    required QuizState quizState,
    required VoidCallback onTap,
  }) {
    final isSelected = quizState.selectedOptionId == option.id;
    final isShowingFeedback = quizState.isShowingFeedback;
    final isCorrect = quizState.lastAnswerResponse?.correctOptionId == option.id;
    final isWronglySelected = isSelected && !isCorrect;

    Color bgColor = Colors.white;
    Color borderColor = Colors.grey.shade300;
    Widget? trailing;

    if (isShowingFeedback) {
      if (isCorrect) {
        bgColor = const Color(0xFFE8F5E9);
        borderColor = AppTheme.correctGreen;
        trailing = const Icon(Icons.check_circle, color: AppTheme.correctGreen);
      } else if (isWronglySelected) {
        bgColor = const Color(0xFFFFEBEE);
        borderColor = AppTheme.wrongRed;
        trailing = const Icon(Icons.close, color: AppTheme.wrongRed);
      }
    } else if (isSelected) {
      borderColor = AppTheme.primaryColor;
      bgColor = Colors.indigo.shade50.withOpacity(0.5);
    }

    return InkWell(
      onTap: isShowingFeedback ? null : onTap,
      borderRadius: BorderRadius.circular(12),
      child: Container(
        padding: const EdgeInsets.all(16),
        decoration: BoxDecoration(
          color: bgColor,
          border: Border.all(color: borderColor, width: isSelected || (isShowingFeedback && (isCorrect || isWronglySelected)) ? 2 : 1),
          borderRadius: BorderRadius.circular(12),
        ),
        child: Row(
          children: [
            Container(
              width: 28,
              height: 28,
              decoration: BoxDecoration(
                color: isShowingFeedback && isCorrect
                    ? AppTheme.correctGreen
                    : isShowingFeedback && isWronglySelected
                        ? AppTheme.wrongRed
                        : Colors.white,
                border: Border.all(
                  color: isShowingFeedback && (isCorrect || isWronglySelected)
                      ? Colors.transparent
                      : Colors.grey.shade400,
                ),
                shape: BoxShape.circle,
              ),
              child: Center(
                child: Text(
                  label,
                  style: TextStyle(
                    color: isShowingFeedback && (isCorrect || isWronglySelected)
                        ? Colors.white
                        : Colors.grey.shade600,
                    fontWeight: FontWeight.bold,
                    fontSize: 12,
                  ),
                ),
              ),
            ),
            const SizedBox(width: 16),
            Expanded(
              child: Text(
                option.text,
                style: TextStyle(
                  fontSize: 15,
                  fontWeight: isShowingFeedback && isCorrect ? FontWeight.bold : FontWeight.w500,
                  color: AppTheme.textPrimaryColor,
                ),
              ),
            ),
            if (trailing != null) trailing,
          ],
        ),
      ),
    );
  }

  Widget _buildExplanation(String text) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: const Color(0xFFE3F2FD),
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: Colors.blue.shade100),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: const [
              Icon(Icons.lightbulb, color: Colors.blue, size: 20),
              SizedBox(width: 8),
              Text(
                'Explanation',
                style: TextStyle(
                  fontWeight: FontWeight.bold,
                  fontSize: 14,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Text(
            text.isNotEmpty ? text : 'The correct answer is derived from the standard definition.',
            style: const TextStyle(
              fontSize: 14,
              color: Color(0xFF45464F),
              height: 1.5,
            ),
          ),
        ],
      ),
    );
  }
}
