import 'package:flutter/material.dart';
import 'package:firebase_auth/firebase_auth.dart';

/// Loveogram Dark Romantic Color Palette
class LoveogramColors {
  static const Color darkBG = Color(0xFF150B18);
  static const Color surface = Color(0xFF241527);
  static const Color border = Color(0xFF3B1A3D);
  static const Color rose = Color(0xFFFF2D7F);
  static const Color lavender = Color(0xFFBAC3FF);
  static const Color surfaceLight = Color(0xFF2C102F);
}

/// A complete, production-ready Material 3 Sign-In and Sign-Up Flutter Screen
/// with seamless Firebase Authentication integration.
class LoveogramAuthScreen extends StatefulWidget {
  final VoidCallback onAuthSuccess;

  const LoveogramAuthScreen({
    super.key,
    required this.onAuthSuccess,
  });

  @override
  State<LoveogramAuthScreen> createState() => _LoveogramAuthScreenState();
}

class _LoveogramAuthScreenState extends State<LoveogramAuthScreen> {
  final _formKey = GlobalKey<FormState>();
  final _auth = FirebaseAuth.instance;

  bool _isSignUpMode = false;
  bool _isLoading = false;
  String? _errorMessage;

  // Controllers
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();
  final _usernameController = TextEditingController();
  final _displayNameController = TextEditingController();
  final _bioController = TextEditingController();

  // Selected Profile Avatar (Unsplash URLs consistent with Android app)
  final List<String> _predefinedAvatars = [
    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
    "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
    "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80"
  ];
  late String _selectedAvatarUrl;

  @override
  void initState() {
    super.initState();
    _selectedAvatarUrl = _predefinedAvatars[0];
  }

  @override
  void dispose() {
    _emailController.dispose();
    _passwordController.dispose();
    _usernameController.dispose();
    _displayNameController.dispose();
    _bioController.dispose();
    super.dispose();
  }

  /// Triggers Firebase authentication flow
  Future<void> _submitAuth() async {
    if (!_formKey.currentState!.validate()) return;

    setState(() {
      _isLoading = true;
      _errorMessage = null;
    });

    final email = _emailController.text.trim();
    final password = _passwordController.text.trim();

    try {
      if (_isSignUpMode) {
        // Create user with Firebase Auth email/password
        UserCredential credential = await _auth.createUserWithEmailAndPassword(
          email: email,
          password: password,
        );

        // Update the newly created Firebase User credentials
        final finalDisplayName = _displayNameController.text.trim().isEmpty 
            ? "Sweet Soul" 
            : _displayNameController.text.trim();

        await credential.user?.updateDisplayName(finalDisplayName);
        await credential.user?.updatePhotoURL(_selectedAvatarUrl);

        // NOTE: In Flutter-Firebase development, you typically sync extra 
        // metadata fields (username, bio, custom avatar) with Firestore users collection here.
        /*
        await FirebaseFirestore.instance.collection('users').doc(credential.user!.uid).set({
          'uid': credential.user!.uid,
          'email': email,
          'username': _usernameController.text.trim().startsWith('@') 
              ? _usernameController.text.trim()
              : '@${_usernameController.text.trim()}',
          'displayName': finalDisplayName,
          'bio': _bioController.text.trim().isEmpty ? "Exploring love frames..." : _bioController.text.trim(),
          'avatarUrl': _selectedAvatarUrl,
          'followersCount': 0,
          'followingCount': 0,
          'isOnline': true,
          'lastActive': DateTime.now().millisecondsSinceEpoch,
          'createdAt': DateTime.now().millisecondsSinceEpoch,
        });
        */
        
        widget.onAuthSuccess();
      } else {
        // Sign-in user
        await _auth.signInWithEmailAndPassword(
          email: email,
          password: password,
        );
        widget.onAuthSuccess();
      }
    } on FirebaseAuthException catch (e) {
      setState(() {
        _errorMessage = e.message ?? "An unexpected authentication error occurred.";
      });
    } catch (e) {
      setState(() {
        _errorMessage = e.toString();
      });
    } finally {
      if (mounted) {
        setState(() {
          _isLoading = false;
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: LoveogramColors.darkBG,
      body: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 24.0, vertical: 32.0),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              const SizedBox(height: 20),

              // Brand Hero Logo Badge
              Container(
                width: 90,
                height: 90,
                decoration: BoxDecoration(
                  color: LoveogramColors.surfaceLight,
                  shape: BoxShape.circle,
                  border: Border.all(color: LoveogramColors.rose, width: 2),
                  boxShadow: [
                    BoxShadow(
                      color: LoveogramColors.rose.withOpacity(0.2),
                      blurRadius: 15,
                      spreadRadius: 2,
                    )
                  ],
                ),
                alignment: Alignment.center,
                child: const Text(
                  "💖",
                  style: TextStyle(fontSize: 42),
                ),
              ),

              const SizedBox(height: 16),

              const Text(
                "Loveogram",
                style: TextStyle(
                  color: Colors.white,
                  fontSize: 32,
                  fontWeight: FontWeight.extrabold,
                  letterSpacing: 1.0,
                ),
              ),

              const Text(
                "Where Authentic Connections Blossom",
                style: TextStyle(
                  color: Colors.white60,
                  fontSize: 13,
                  fontStyle: FontStyle.italic,
                ),
              ),

              const SizedBox(height: 32),

              // Material 3 Authentic Toggle Tabs Row
              Container(
                height: 50,
                padding: const EdgeInsets.all(4),
                decoration: BoxDecoration(
                  color: LoveogramColors.surface,
                  borderRadius: BorderRadius.circular(25),
                ),
                child: Row(
                  children: [
                    Expanded(
                      child: GestureDetector(
                        onTap: () {
                          setState(() {
                            _isSignUpMode = false;
                            _errorMessage = null;
                          });
                        },
                        child: Container(
                          alignment: Alignment.center,
                          decoration: BoxDecoration(
                            color: !_isSignUpMode ? LoveogramColors.rose : Colors.transparent,
                            borderRadius: BorderRadius.circular(21),
                          ),
                          child: Text(
                            "Sign In",
                            style: TextStyle(
                              color: !_isSignUpMode ? Colors.white : Colors.white54,
                              fontWeight: FontWeight.bold,
                              fontSize: 14,
                            ),
                          ),
                        ),
                      ),
                    ),
                    Expanded(
                      child: GestureDetector(
                        onTap: () {
                          setState(() {
                            _isSignUpMode = true;
                            _errorMessage = null;
                          });
                        },
                        child: Container(
                          alignment: Alignment.center,
                          decoration: BoxDecoration(
                            color: _isSignUpMode ? LoveogramColors.rose : Colors.transparent,
                            borderRadius: BorderRadius.circular(21),
                          ),
                          child: Text(
                            "Create Account",
                            style: TextStyle(
                              color: _isSignUpMode ? Colors.white : Colors.white54,
                              fontWeight: FontWeight.bold,
                              fontSize: 14,
                            ),
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),

              const SizedBox(height: 24),

              // Credential Inputs Card Container
              Card(
                color: LoveogramColors.surface,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(24),
                  side: const BorderSide(color: LoveogramColors.border),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(20.0),
                  child: Form(
                    key: _formKey,
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.stretch,
                      children: [
                        // Email TextField
                        TextFormField(
                          controller: _emailController,
                          keyboardType: TextInputType.emailAddress,
                          style: const TextStyle(color: Colors.white),
                          decoration: _inputDecoration(
                            label: "Email Address",
                            icon: Icons.email,
                          ),
                          validator: (value) {
                            if (value == null || value.trim().isEmpty) {
                              return "Please enter your email.";
                            }
                            if (!value.contains("@")) {
                              return "Please enter a valid email address.";
                            }
                            return null;
                          },
                        ),

                        const SizedBox(height: 12),

                        // Password TextField
                        TextFormField(
                          controller: _passwordController,
                          obscureText: true,
                          style: const TextStyle(color: Colors.white),
                          decoration: _inputDecoration(
                            label: "Secure Password",
                            icon: Icons.lock,
                          ),
                          validator: (value) {
                            if (value == null || value.isEmpty) {
                              return "Please enter a password.";
                            }
                            if (value.length < 6) {
                              return "Password must be at least 6 characters.";
                            }
                            return null;
                          },
                        ),

                        // Render extra fields for account setup
                        if (_isSignUpMode) ...[
                          const SizedBox(height: 12),

                          // Username Field
                          TextFormField(
                            controller: _usernameController,
                            style: const TextStyle(color: Colors.white),
                            decoration: _inputDecoration(
                              label: "Aesthetic @username",
                              icon: Icons.account_circle,
                            ),
                            validator: (value) {
                              if (value == null || value.trim().isEmpty) {
                                return "Please choose an identifier username.";
                              }
                              return null;
                            },
                          ),

                          const SizedBox(height: 12),

                          // Display Name Field
                          TextFormField(
                            controller: _displayNameController,
                            style: const TextStyle(color: Colors.white),
                            decoration: _inputDecoration(
                              label: "Romantic Display Name",
                              icon: Icons.person,
                            ),
                          ),

                          const SizedBox(height: 12),

                          // Bio Introduction Text Box
                          TextFormField(
                            controller: _bioController,
                            style: const TextStyle(color: Colors.white),
                            maxLines: 3,
                            decoration: _inputDecoration(
                              label: "Poetic Introduction Bio",
                              icon: Icons.favorite,
                            ),
                          ),

                          const SizedBox(height: 16),

                          // Avatar Profile Picker Headings
                          const Text(
                            "Choose Your Profile Avatar",
                            style: TextStyle(
                              color: LoveogramColors.lavender,
                              fontSize: 12,
                              fontWeight: FontWeight.bold,
                            ),
                          ),

                          const SizedBox(height: 10),

                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: _predefinedAvatars.map((url) {
                              final isSelected = _selectedAvatarUrl == url;
                              return GestureDetector(
                                onTap: () {
                                  setState(() {
                                    _selectedAvatarUrl = url;
                                  });
                                },
                                child: Container(
                                  width: 54,
                                  height: 54,
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    border: Border.all(
                                      color: isSelected ? LoveogramColors.lavender : Colors.transparent,
                                      width: isSelected ? 3.0 : 1.0,
                                    ),
                                  ),
                                  child: ClipOval(
                                    child: Image.network(
                                      url,
                                      fit: BoxFit.cover,
                                      errorBuilder: (context, error, stackTrace) {
                                        return Container(color: Colors.grey);
                                      },
                                    ),
                                  ),
                                ),
                              );
                            }).toList(),
                          ),
                        ],

                        const SizedBox(height: 20),

                        // Error message indicator
                        if (_errorMessage != null) ...[
                          Text(
                            _errorMessage!,
                            style: const TextStyle(
                              color: Colors.red,
                              fontSize: 12,
                              fontWeight: FontWeight.bold,
                            ),
                            textAlign: TextAlign.center,
                          ),
                          const SizedBox(height: 12),
                        ],

                        // Authentic Action Buttons
                        _isLoading
                            ? const Center(
                                child: CircularProgressIndicator(
                                  color: LoveogramColors.rose,
                                ),
                              )
                            : ElevatedButton(
                                onPressed: _submitAuth,
                                style: ElevatedButton.styleFrom(
                                  backgroundColor: LoveogramColors.rose,
                                  foregroundColor: Colors.white,
                                  padding: const EdgeInsets.symmetric(vertical: 14),
                                  shape: RoundedRectangleBorder(
                                    borderRadius: BorderRadius.circular(25),
                                  ),
                                ),
                                child: Text(
                                  _isSignUpMode ? "Begin Love Odyssey ✨" : "Enter Dream Hub 💫",
                                  style: const TextStyle(
                                    fontSize: 15,
                                    fontWeight: FontWeight.bold,
                                  ),
                                ),
                              ),
                      ],
                    ),
                  ),
                ),
              ),

              const SizedBox(height: 40),
            ],
          ),
        ),
      ),
    );
  }

  /// Reusable theme-adapted custom input decorative style
  InputDecoration _inputDecoration({required String label, required IconData icon}) {
    return InputDecoration(
      labelText: label,
      labelStyle: const TextStyle(color: Colors.grey, fontSize: 13),
      prefixIcon: Icon(icon, color: LoveogramColors.rose, size: 20),
      filled: false,
      isDense: true,
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: LoveogramColors.border),
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: LoveogramColors.lavender),
      ),
      errorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Colors.red),
      ),
      focusedErrorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Colors.red, width: 1.5),
      ),
    );
  }
}
