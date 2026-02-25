import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:url_launcher/url_launcher.dart';
import 'package:preppyq_flutter/core/api/api_service.dart';
import 'package:preppyq_flutter/core/models/user.dart';

class AuthState {
// ... existing code ...
  final User? user;
  final String? token;
  final bool isLoading;
  final String? error;
  final String? otpSessionId;
  final String? mobileNumber;

  AuthState({
    this.user,
    this.token,
    this.isLoading = false,
    this.error,
    this.otpSessionId,
    this.mobileNumber,
  });

  AuthState copyWith({
    User? user,
    String? token,
    bool? isLoading,
    String? error,
    String? otpSessionId,
    String? mobileNumber,
  }) {
    return AuthState(
      user: user ?? this.user,
      token: token ?? this.token,
      isLoading: isLoading ?? this.isLoading,
      error: error,
      otpSessionId: otpSessionId ?? this.otpSessionId,
      mobileNumber: mobileNumber ?? this.mobileNumber,
    );
  }
}

class AuthNotifier extends StateNotifier<AuthState> {
  final ApiService _apiService;

  AuthNotifier(this._apiService) : super(AuthState());

  Future<void> signInWithGoogle() async {
    const url = 'http://localhost:8080/oauth2/authorization/google';
    if (await canLaunchUrl(Uri.parse(url))) {
      await launchUrl(
        Uri.parse(url),
        mode: LaunchMode.externalApplication,
      );
    } else {
      state = state.copyWith(error: 'Could not launch Google login');
    }
  }

  Future<bool> sendOtp(String mobile) async {
// ... existing code ...
    state = state.copyWith(isLoading: true, error: null, mobileNumber: mobile);
    try {
      final sessionId = await _apiService.sendOtp(mobile);
      state = state.copyWith(isLoading: false, otpSessionId: sessionId);
      return true;
    } catch (e) {
      state = state.copyWith(isLoading: false, error: e.toString());
      return false;
    }
  }

  Future<bool> verifyOtp(String otp) async {
    if (state.otpSessionId == null || state.mobileNumber == null) {
      state = state.copyWith(error: 'Session expired. Please try again.');
      return false;
    }

    state = state.copyWith(isLoading: true, error: null);
    try {
      final authResponse = await _apiService.verifyOtp(
        state.mobileNumber!,
        otp,
        state.otpSessionId!,
      );
      state = state.copyWith(
        isLoading: false,
        user: authResponse.user,
        token: authResponse.token,
      );
      return true;
    } catch (e) {
      state = state.copyWith(isLoading: false, error: e.toString());
      return false;
    }
  }

  void logout() {
    state = AuthState();
  }
}

final authProvider = StateNotifierProvider<AuthNotifier, AuthState>((ref) {
  return AuthNotifier(ref.watch(apiServiceProvider));
});
