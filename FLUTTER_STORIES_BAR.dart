import 'package:flutter/material.dart';

/// Loveogram Custom Material 3 Aesthetic Palette
class LoveogramColors {
  static const Color darkBG = Color(0xFF150B18);
  static const Color surface = Color(0xFF241527);
  static const Color border = Color(0xFF3B1A3D);
  static const Color rose = Color(0xFFFF2D7F);
  static const Color lavender = Color(0xFFBAC3FF);
  static const Color surfaceLight = Color(0xFF2C102F);
  static const Color premiumAmber = Color(0xFFFFB300);
}

/// Dynamic story data structure mimicking the Firestore collection schema
class LoveogramStory {
  final String id;
  final String displayName;
  final String username;
  final String avatarUrl;
  final String mediaUrl;
  final String caption;
  final String storyType; // "NORMAL", "POLL", "QA", "QUIZ"
  final bool hasUnread;

  // Poll Specifics
  final String? question;
  final String? optionA;
  final String? optionB;
  final int votesA;
  final int votesB;

  LoveogramStory({
    required this.id,
    required this.displayName,
    required this.username,
    required this.avatarUrl,
    required this.mediaUrl,
    required this.caption,
    this.storyType = "NORMAL",
    this.hasUnread = true,
    this.question,
    this.optionA,
    this.optionB,
    this.votesA = 0,
    this.votesB = 0,
  });
}

/// A premium, responsive Flutter widget displaying a top-bar of live stories.
/// Features high-contrast glowing progress indicators and custom route transitions
/// to an immersive full-screen stories player with interactive polling and tap-to-advance features.
class LoveogramStoriesBar extends StatefulWidget {
  final List<LoveogramStory> stories;
  final Function(String)? onStoryDismiss;

  const LoveogramStoriesBar({
    super.key,
    required this.stories,
    this.onStoryDismiss,
  });

  @override
  State<LoveogramStoriesBar> createState() => _LoveogramStoriesBarState();
}

class _LoveogramStoriesBarState extends State<LoveogramStoriesBar> {
  @override
  Widget build(BuildContext context) {
    return Container(
      height: 110,
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: ListView.builder(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.symmetric(horizontal: 12.0),
        itemCount: widget.stories.length + 1,
        itemBuilder: (context, index) {
          if (index == 0) {
            // "Your Story" add prompt
            return _buildAddStoryThumbnail();
          }

          final story = widget.stories[index - 1];
          return _buildStoryThumbnail(story);
        },
      ),
    );
  }

  /// Self-user Add Story Thumbnail prompt
  Widget _buildAddStoryThumbnail() {
    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 6.0),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Stack(
            children: [
              Container(
                width: 64,
                height: 64,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  border: Border.all(color: LoveogramColors.border, width: 2),
                ),
                child: const Padding(
                  padding: EdgeInsets.all(3.0),
                  child: CircleAvatar(
                    radius: 28,
                    backgroundImage: NetworkImage(
                      "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
                    ),
                  ),
                ),
              ),
              Positioned(
                bottom: 0,
                right: 0,
                child: Container(
                  height: 22,
                  width: 22,
                  decoration: const BoxDecoration(
                    color: LoveogramColors.rose,
                    shape: BoxShape.circle,
                  ),
                  child: const Icon(
                    Icons.add,
                    color: Colors.white,
                    size: 14,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 6),
          const Text(
            "Your story",
            style: TextStyle(
              color: Colors.white60,
              fontSize: 10,
              fontWeight: FontWeight.w500,
            ),
          ),
        ],
      ),
    );
  }

  /// Dynamic high-fidelity Story ring widget with custom page transitions
  Widget _buildStoryThumbnail(LoveogramStory story) {
    // Generate distinct glowing colors for stories based on type
    final List<Color> glowColors = story.storyType == "POLL" || story.storyType == "QUIZ"
        ? [LoveogramColors.premiumAmber, LoveogramColors.rose]
        : [LoveogramColors.rose, LoveogramColors.lavender];

    return GestureDetector(
      onTap: () {
        Navigator.of(context).push(
          PageRouteBuilder(
            opaque: false,
            transitionDuration: const Duration(milliseconds: 350),
            reverseTransitionDuration: const Duration(milliseconds: 250),
            pageBuilder: (context, animation, secondaryAnimation) {
              return FadeTransition(
                opacity: animation,
                child: LoveogramStoryViewerScreen(
                  stories: widget.stories,
                  initialIndex: widget.stories.indexOf(story),
                ),
              );
            },
          ),
        );
      },
      child: Container(
        margin: const EdgeInsets.symmetric(horizontal: 6.0),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Hero(
              tag: "st_avatar_${story.id}",
              child: Container(
                width: 64,
                height: 64,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: story.hasUnread
                      ? SweepGradient(colors: glowColors)
                      : null,
                  border: !story.hasUnread
                      ? Border.all(color: Colors.white24, width: 1.5)
                      : null,
                ),
                child: Padding(
                  padding: const EdgeInsets.all(3.0),
                  child: Container(
                    decoration: const BoxDecoration(
                      shape: BoxShape.circle,
                      color: LoveogramColors.darkBG,
                    ),
                    padding: const EdgeInsets.all(2.0),
                    child: CircleAvatar(
                      radius: 26,
                      backgroundImage: NetworkImage(story.avatarUrl),
                      backgroundColor: LoveogramColors.surfaceLight,
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 6),
            SizedBox(
              width: 64,
              child: Text(
                story.displayName,
                style: const TextStyle(
                  color: Colors.white,
                  fontSize: 10,
                  fontWeight: FontWeight.w500,
                  overflow: TextOverflow.ellipsis,
                ),
                textAlign: TextAlign.center,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Immersive, Premium Full-screen Story Player Screen with gesture-interactions.
class LoveogramStoryViewerScreen extends StatefulWidget {
  final List<LoveogramStory> stories;
  final int initialIndex;

  const LoveogramStoryViewerScreen({
    super.key,
    required this.stories,
    required this.initialIndex,
  });

  @override
  State<LoveogramStoryViewerScreen> createState() => _LoveogramStoryViewerScreenState();
}

class _LoveogramStoryViewerScreenState extends State<LoveogramStoryViewerScreen>
    with SingleTickerProviderStateMixin {
  late PageController _pageController;
  late AnimationController _progressController;

  int _currentIndex = 0;
  bool _isHolding = false;

  @override
  void initState() {
    super.initState();
    _currentIndex = widget.initialIndex;
    _pageController = PageController(initialPage: _currentIndex);

    _progressController = AnimationController(
      vsync: this,
      duration: const Duration(seconds: 5),
    );

    _progressController.addStatusListener((status) {
      if (status == AnimationStatus.completed) {
        _advanceStory();
      }
    });

    _startProgress();
  }

  @override
  void dispose() {
    _pageController.dispose();
    _progressController.dispose();
    super.dispose();
  }

  void _startProgress() {
    _progressController.reset();
    _progressController.forward();
  }

  /// Interactive advance to next story or dismiss if finalized
  void _advanceStory() {
    if (_currentIndex < widget.stories.length - 1) {
      setState(() {
        _currentIndex++;
      });
      _pageController.nextPage(
        duration: const Duration(milliseconds: 300),
        curve: Curves.easeInOut,
      );
      _startProgress();
    } else {
      Navigator.of(context).pop();
    }
  }

  /// Interactive step back to previous story
  void _stepBackStory() {
    if (_currentIndex > 0) {
      setState(() {
        _currentIndex--;
      });
      _pageController.previousPage(
        duration: const Duration(milliseconds: 300),
        curve: Curves.easeInOut,
      );
      _startProgress();
    } else {
      // Re-start current first story
      _startProgress();
    }
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onLongPressDown: (_) {
        setState(() {
          _isHolding = true;
        });
        _progressController.stop();
      },
      onLongPressUp: () {
        setState(() {
          _isHolding = false;
        });
        _progressController.forward();
      },
      child: Scaffold(
        backgroundColor: Colors.black,
        body: Stack(
          children: [
            // Immersive Page View
            PageView.builder(
              controller: _pageController,
              physics: const NeverScrollableScrollPhysics(),
              itemCount: widget.stories.length,
              itemBuilder: (context, index) {
                final currentStory = widget.stories[index];
                return Stack(
                  fit: StackFit.expand,
                  children: [
                    // Dynamic full-screen photo content
                    Image.network(
                      currentStory.mediaUrl,
                      fit: BoxFit.cover,
                      errorBuilder: (context, error, stackTrace) {
                        return Container(
                          color: LoveogramColors.surface,
                          child: const Center(
                            child: Icon(Icons.broken_image, color: Colors.white30, size: 48),
                          ),
                        );
                      },
                    ),

                    // Soft vignette overlays
                    const DecoratedBox(
                      decoration: BoxDecoration(
                        gradient: LinearGradient(
                          begin: Alignment.topCenter,
                          end: Alignment.bottomCenter,
                          colors: [
                            Colors.black54,
                            Colors.transparent,
                            Colors.transparent,
                            Colors.black85,
                          ],
                          stops: [0.0, 0.2, 0.8, 1.0],
                        ),
                      ),
                    ),

                    // Story Elements: interactive templates
                    _buildStoryInteractiveElements(currentStory),
                  ],
                );
              },
            ),

            // Timers & Dynamic Header bar overlay
            SafeArea(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  const SizedBox(height: 8),
                  _buildProgressTimers(),
                  const SizedBox(height: 12),
                  _buildStoryHeader(),
                ],
              ),
            ),

            // Left/Right touch hotspots for tap-to-navigation
            Row(
              children: [
                Expanded(
                  child: GestureDetector(
                    onTap: _stepBackStory,
                    child: Container(color: Colors.transparent),
                  ),
                ),
                Expanded(
                  child: GestureDetector(
                    onTap: _advanceStory,
                    child: Container(color: Colors.transparent),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  /// Builds row of individual Story line segments indicating timing progress
  Widget _buildProgressTimers() {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16.0),
      child: Row(
        children: List.generate(widget.stories.length, (idx) {
          return Expanded(
            child: Container(
              height: 3,
              margin: const EdgeInsets.symmetric(horizontal: 2.0),
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(1.5),
                color: Colors.white24,
              ),
              child: ClipRRect(
                borderRadius: BorderRadius.circular(1.5),
                child: LayoutBuilder(
                  builder: (context, constraints) {
                    double progress = 0.0;
                    if (idx < _currentIndex) {
                      progress = 1.0;
                    } else if (idx == _currentIndex) {
                      return AnimatedBuilder(
                        animation: _progressController,
                        builder: (context, child) {
                          return Align(
                            alignment: Alignment.centerLeft,
                            child: Container(
                              width: constraints.maxWidth * _progressController.value,
                              color: Colors.white,
                            ),
                          );
                        },
                      );
                    }
                    return Container(
                      width: progress * constraints.maxWidth,
                      color: progress == 1.0 ? Colors.white : Colors.transparent,
                    );
                  },
                ),
              ),
            ),
          );
        }),
      ),
    );
  }

  /// Dynamic Top creator profile bar
  Widget _buildStoryHeader() {
    final activeStory = widget.stories[_currentIndex];

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16.0),
      child: Row(
        children: [
          CircleAvatar(
            radius: 18,
            backgroundImage: NetworkImage(activeStory.avatarUrl),
            backgroundColor: LoveogramColors.surfaceLight,
          ),
          const SizedBox(width: 10),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  activeStory.displayName,
                  style: const TextStyle(
                    color: Colors.white,
                    fontWeight: FontWeight.bold,
                    fontSize: 13,
                  ),
                ),
                Text(
                  activeStory.username,
                  style: TextStyle(
                    color: Colors.white.withOpacity(0.6),
                    fontSize: 10,
                  ),
                ),
              ],
            ),
          ),
          IconButton(
            icon: const Icon(Icons.close, color: Colors.white, size: 24),
            onPressed: () {
              Navigator.of(context).pop();
            },
          ),
        ],
      ),
    );
  }

  /// Renders Interactive Polls, Ask Me Questions input templates inside Stories
  Widget _buildStoryInteractiveElements(LoveogramStory story) {
    return Positioned(
      bottom: 48,
      left: 20,
      right: 20,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        mainAxisSize: MainAxisSize.min,
        children: [
          // Render Polls Card if current type is "POLL"
          if (story.storyType == "POLL" && story.question != null) ...[
            Card(
              color: Colors.black.withOpacity(0.7),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(16),
                side: BorderSide(color: Colors.white.withOpacity(0.15)),
              ),
              child: Padding(
                padding: const EdgeInsets.all(16.0),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      story.question!,
                      style: const TextStyle(
                        color: Colors.white,
                        fontWeight: FontWeight.bold,
                        fontSize: 14,
                      ),
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: OutlinedButton(
                            onPressed: () {
                              ScaffoldMessenger.of(context).showSnackBar(
                                const SnackBar(
                                  content: Text("Voted option A! Beautiful! 🌅✨"),
                                  duration: Duration(milliseconds: 1000),
                                ),
                              );
                            },
                            style: OutlinedButton.styleFrom(
                              side: const BorderSide(color: LoveogramColors.rose),
                              shape: RoundedRectangleBorder(
                                borderRadius: BorderRadius.circular(12),
                              ),
                            ),
                            child: Padding(
                              padding: const EdgeInsets.all(10.0),
                              child: Text(
                                story.optionA ?? "Yes",
                                style: const TextStyle(color: Colors.white, fontSize: 12),
                                textAlign: TextAlign.center,
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: OutlinedButton(
                            onPressed: () {
                              ScaffoldMessenger.of(context).showSnackBar(
                                const SnackBar(
                                  content: Text("Voted option B! Sweet! 🌌🎹"),
                                  duration: Duration(milliseconds: 1000),
                                ),
                              );
                            },
                            style: OutlinedButton.styleFrom(
                              side: const BorderSide(color: LoveogramColors.lavender),
                              shape: RoundedRectangleBorder(
                                borderRadius: BorderRadius.circular(12),
                              ),
                            ),
                            child: Padding(
                              padding: const EdgeInsets.all(10.0),
                              child: Text(
                                story.optionB ?? "No",
                                style: const TextStyle(color: Colors.white, fontSize: 12),
                                textAlign: TextAlign.center,
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
          ],

          // Story Captions / Diary entries
          if (story.caption.isNotEmpty)
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
              decoration: BoxDecoration(
                color: Colors.black38,
                borderRadius: BorderRadius.circular(8),
              ),
              child: Text(
                story.caption,
                style: const TextStyle(
                  color: Colors.white,
                  fontSize: 13,
                  fontWeight: FontWeight.w500,
                  height: 1.4,
                ),
                textAlign: TextAlign.center,
              ),
            ),
        ],
      ),
    );
  }
}
