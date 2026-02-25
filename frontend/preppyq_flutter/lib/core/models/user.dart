enum AuthProvider {
  LOCAL,
  GOOGLE,
  MOBILE_OTP
}

class User {
  final int id;
  final String? email;
  final String? mobile;
  final String fullName;
  final String? avatarUrl;
  final AuthProvider provider;
  final bool emailVerified;
  final bool mobileVerified;
  final String role;
  final DateTime createdAt;

  User({
    required this.id,
    this.email,
    this.mobile,
    required this.fullName,
    this.avatarUrl,
    required this.provider,
    required this.emailVerified,
    required this.mobileVerified,
    required this.role,
    required this.createdAt,
  });

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      id: json['id'],
      email: json['email'],
      mobile: json['mobile'],
      fullName: json['fullName'],
      avatarUrl: json['avatarUrl'],
      provider: _parseAuthProvider(json['provider']),
      emailVerified: json['emailVerified'] ?? false,
      mobileVerified: json['mobileVerified'] ?? false,
      role: json['role'] ?? 'USER',
      createdAt: DateTime.parse(json['createdAt']),
    );
  }

  static AuthProvider _parseAuthProvider(String? provider) {
    switch (provider) {
      case 'GOOGLE':
        return AuthProvider.GOOGLE;
      case 'MOBILE_OTP':
        return AuthProvider.MOBILE_OTP;
      default:
        return AuthProvider.LOCAL;
    }
  }
}
