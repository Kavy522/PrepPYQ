import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:preppyq_flutter/core/theme/app_theme.dart';
import 'package:preppyq_flutter/features/onboarding/presentation/screens/splash_screen.dart';
import 'package:preppyq_flutter/features/onboarding/presentation/screens/onboarding_screen.dart';
import 'package:preppyq_flutter/features/auth/presentation/screens/login_screen.dart';
import 'package:preppyq_flutter/features/auth/presentation/screens/otp_verification_screen.dart';
import 'package:preppyq_flutter/features/home/presentation/screens/home_screen.dart';
import 'package:preppyq_flutter/features/home/presentation/screens/subject_detail_screen.dart';
import 'package:preppyq_flutter/features/quiz/presentation/screens/quiz_session_screen.dart';
import 'package:preppyq_flutter/features/quiz/presentation/screens/quiz_results_screen.dart';
import 'package:preppyq_flutter/core/models/subject.dart';

void main() {
  runApp(
    const ProviderScope(
      child: PrepPyqApp(),
    ),
  );
}

class PrepPyqApp extends StatelessWidget {
  const PrepPyqApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'PYQ10',
      theme: AppTheme.theme,
      debugShowCheckedModeBanner: false,
      initialRoute: '/',
      onGenerateRoute: (settings) {
        if (settings.name == '/') {
          return MaterialPageRoute(builder: (_) => const SplashScreen());
        } else if (settings.name == '/onboarding') {
          return MaterialPageRoute(builder: (_) => const OnboardingScreen());
        } else if (settings.name == '/login') {
          return MaterialPageRoute(builder: (_) => const LoginScreen());
        } else if (settings.name == '/otp-verify') {
          return MaterialPageRoute(builder: (_) => const OtpVerificationScreen());
        } else if (settings.name == '/home') {
          return MaterialPageRoute(builder: (_) => const HomeScreen());
        } else if (settings.name == '/subject-detail') {
          final subject = settings.arguments as Subject;
          return MaterialPageRoute(
            builder: (_) => SubjectDetailScreen(subject: subject),
          );
        } else if (settings.name == '/quiz-session') {
          return MaterialPageRoute(builder: (_) => const QuizSessionScreen());
        } else if (settings.name == '/quiz-results') {
          return MaterialPageRoute(builder: (_) => const QuizResultsScreen());
        }
        return null;
      },
    );
  }
}
