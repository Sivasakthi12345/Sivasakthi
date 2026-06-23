import 'package:flutter/material.dart';

/// Loveogram Custom Aesthetic Color Scheme
class LoveogramColors {
  static const Color darkBG = Color(0xFF150B18);
  static const Color surface = Color(0xFF241527);
  static const Color border = Color(0xFF3B1A3D);
  static const Color rose = Color(0xFFFF2D7F);
  static const Color lavender = Color(0xFFBAC3FF);
  static const Color surfaceLight = Color(0xFF2C102F);
  static const Color premiumAmber = Color(0xFFFFB300);
}

/// A custom Explore Item containing trending post snapshots
class ExploreItem {
  final String id;
  final String imageUrl;
  final String title;
  final String category;
  final int heartsCount;
  final String curatorName;

  ExploreItem({
    required this.id,
    required this.imageUrl,
    required this.title,
    required this.category,
    required this.heartsCount,
    required this.curatorName,
  });
}

class LoveogramExploreScreen extends StatefulWidget {
  const LoveogramExploreScreen({super.key});

  @override
  State<LoveogramExploreScreen> createState() => _LoveogramExploreScreenState();
}

class _LoveogramExploreScreenState extends State<LoveogramExploreScreen> {
  final TextEditingController _searchController = TextEditingController();
  
  String _selectedCategory = "All";
  String _searchQuery = "";

  // Categorized tags
  final List<String> _categories = [
    "All",
    "Letters ✉️",
    "Diaries 📖",
    "Melodies 🎵",
    "Artistry 🎨",
    "Starlight 🌌",
    "Wanderlust ✈️"
  ];

  // Pre-configured premium Unsplash images to populate explore feed beautifully
  final List<ExploreItem> _exploreItems = [
    ExploreItem(
      id: "exp_1",
      imageUrl: "https://images.unsplash.com/photo-1518199266791-5375a83190b7?auto=format&fit=crop&w=400&q=80",
      title: "Midsummer Romance and Golden Sunsets",
      category: "Letters ✉️",
      heartsCount: 1243,
      curatorName: "Bella Rose",
    ),
    ExploreItem(
      id: "exp_2",
      imageUrl: "https://images.unsplash.com/photo-1516589178581-6cd7833ae3b2?auto=format&fit=crop&w=400&q=80",
      title: "Handwritten secrets under the willow tree",
      category: "Diaries 📖",
      heartsCount: 894,
      curatorName: "Julian K.",
    ),
    ExploreItem(
      id: "exp_3",
      imageUrl: "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=400&q=80",
      title: "Midnight Synths & Dreamy Acoustic Solos",
      category: "Melodies 🎵",
      heartsCount: 2012,
      curatorName: "Luna Tune",
    ),
    ExploreItem(
      id: "exp_4",
      imageUrl: "https://images.unsplash.com/photo-1513364776144-60967b0f800f?auto=format&fit=crop&w=400&q=80",
      title: "Watercolor brushes dripping with affection",
      category: "Artistry 🎨",
      heartsCount: 562,
      curatorName: "Artisanal Soul",
    ),
    ExploreItem(
      id: "exp_5",
      imageUrl: "https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?auto=format&fit=crop&w=400&q=80",
      title: "Catching nebula dust with you on rooftops",
      category: "Starlight 🌌",
      heartsCount: 3105,
      curatorName: "Stella Nova",
    ),
    ExploreItem(
      id: "exp_6",
      imageUrl: "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?auto=format&fit=crop&w=400&q=80",
      title: "Running wild along secret cliffs of Amalfi",
      category: "Wanderlust ✈️",
      heartsCount: 1720,
      curatorName: "Marco Polo",
    ),
    ExploreItem(
      id: "exp_7",
      imageUrl: "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
      title: "The scent of old paperbacks and your laughter",
      category: "Diaries 📖",
      heartsCount: 934,
      curatorName: "Bella Rose",
    ),
    ExploreItem(
      id: "exp_8",
      imageUrl: "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=400&q=80",
      title: "Lo-Fi Beats matching your steady heartbeats",
      category: "Melodies 🎵",
      heartsCount: 1489,
      curatorName: "Synth Kid",
    ),
  ];

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  /// Filters list dynamically based on search controller query and categories
  List<ExploreItem> get _filteredItems {
    return _exploreItems.where((item) {
      final matchesCategory = _selectedCategory == "All" || item.category == _selectedCategory;
      final matchesSearch = _searchQuery.isEmpty ||
          item.title.toLowerCase().contains(_searchQuery.toLowerCase()) ||
          item.curatorName.toLowerCase().contains(_searchQuery.toLowerCase());
      return matchesCategory && matchesSearch;
    }).toList();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: LoveogramColors.darkBG,
      body: SafeArea(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const SizedBox(height: 16),
            
            // Modern Material 3 Search Bar with trailing icon accents
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16.0),
              child: _buildSearchBar(),
            ),

            const SizedBox(height: 14),

            // Horizontal Categorized Trending Tags using Material 3 Chips
            _buildCategoriesChipsBar(),

            const SizedBox(height: 10),

            // Explore Grid or Empty state
            Expanded(
              child: _filteredItems.isEmpty
                  ? _buildNoResultsState()
                  : _buildExploreMasonryGrid(),
            ),
          ],
        ),
      ),
    );
  }

  /// Modern custom styled M3 Search Textfield
  Widget _buildSearchBar() {
    return Container(
      decoration: BoxDecoration(
        color: LoveogramColors.surface,
        borderRadius: BorderRadius.circular(28),
        border: Border.all(color: LoveogramColors.border),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withOpacity(0.1),
            blurRadius: 8,
            offset: const Offset(0, 4),
          )
        ],
      ),
      child: TextField(
        controller: _searchController,
        style: const TextStyle(color: Colors.white, fontSize: 14),
        onChanged: (val) {
          setState(() {
            _searchQuery = val;
          });
        },
        decoration: InputDecoration(
          hintText: "Explore diaries, melodies or curators...",
          hintStyle: TextStyle(color: Colors.white.withOpacity(0.3), fontSize: 13),
          prefixIcon: const Icon(Icons.search, color: LoveogramColors.rose, size: 22),
          suffixIcon: _searchController.text.isNotEmpty
              ? IconButton(
                  icon: const Icon(Icons.clear, color: Colors.white54, size: 18),
                  onPressed: () {
                    setState(() {
                      _searchController.clear();
                      _searchQuery = "";
                    });
                  },
                )
              : const Icon(Icons.tune, color: LoveogramColors.lavender, size: 20),
          border: InputBorder.none,
          contentPadding: const EdgeInsets.symmetric(vertical: 14),
        ),
      ),
    );
  }

  /// Horizontal scrolling bar for categorized trending chips
  Widget _buildCategoriesChipsBar() {
    return SizedBox(
      height: 52,
      child: ListView.builder(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.symmetric(horizontal: 12.0),
        itemCount: _categories.length,
        itemBuilder: (context, index) {
          final category = _categories[index];
          final isSelected = _selectedCategory == category;

          return Padding(
            padding: const EdgeInsets.symmetric(horizontal: 4.0, vertical: 6.0),
            child: ChoiceChip(
              label: Text(
                category,
                style: TextStyle(
                  color: isSelected ? Colors.white : Colors.white70,
                  fontSize: 12,
                  fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,
                ),
              ),
              selected: isSelected,
              onSelected: (selected) {
                setState(() {
                  _selectedCategory = category;
                });
              },
              selectedColor: LoveogramColors.rose,
              backgroundColor: LoveogramColors.surface,
              showCheckmark: false,
              elevation: isSelected ? 4 : 0,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(20),
                side: BorderSide(
                  color: isSelected ? LoveogramColors.rose : LoveogramColors.border,
                ),
              ),
            ),
          );
        },
      ),
    );
  }

  /// Double-column staggered visual Grid
  Widget _buildExploreMasonryGrid() {
    final items = _filteredItems;
    
    return GridView.builder(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 2,
        crossAxisSpacing: 12,
        mainAxisSpacing: 12,
        childAspectRatio: 0.72,
      ),
      itemCount: items.length,
      itemBuilder: (context, index) {
        final item = items[index];
        return _buildExploreCard(item);
      },
    );
  }

  /// Individual tactile Grid Card with beautiful styling and responsive touch interactions
  Widget _buildExploreCard(ExploreItem item) {
    return Card(
      color: LoveogramColors.surface,
      elevation: 3,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(20),
        side: const BorderSide(color: Color(0xFF2C102F)),
      ),
      clipBehavior: Clip.antiAlias,
      child: IncwellTouchFeedback(
        onTap: () {
          // Visual action
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text("Connecting with ${item.curatorName}'s heart... 💖"),
              duration: const Duration(seconds: 1),
              backgroundColor: LoveogramColors.rose,
            ),
          );
        },
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            // Scaled Picture container with custom tag badge
            Expanded(
              child: Stack(
                fit: StackFit.expand,
                children: [
                  Image.network(
                    item.imageUrl,
                    fit: BoxFit.cover,
                    errorBuilder: (context, error, stackTrace) {
                      return Container(color: LoveogramColors.surfaceLight);
                    },
                  ),
                  
                  // Dark bottom gradient shadow for text overlays
                  const DecoratedBox(
                    decoration: BoxDecoration(
                      gradient: LinearGradient(
                        begin: Alignment.topCenter,
                        end: Alignment.bottomCenter,
                        colors: [Colors.transparent, Colors.black85],
                      ),
                    ),
                  ),

                  // Category tag top-left float
                  Positioned(
                    top: 8,
                    left: 8,
                    child: Container(
                      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                      decoration: BoxDecoration(
                        color: Colors.black.withOpacity(0.6),
                        borderRadius: BorderRadius.circular(10),
                      ),
                      child: Text(
                        item.category,
                        style: const TextStyle(
                          color: LoveogramColors.lavender,
                          fontSize: 9,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                    ),
                  ),

                  // Heart Count overlay
                  Positioned(
                    bottom: 8,
                    right: 8,
                    child: Container(
                      padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 3),
                      decoration: BoxDecoration(
                        color: LoveogramColors.rose.withOpacity(0.85),
                        borderRadius: BorderRadius.circular(10),
                      ),
                      child: Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          const Icon(Icons.favorite, color: Colors.white, size: 10),
                          const SizedBox(width: 4),
                          Text(
                            item.heartsCount.toString(),
                            style: const TextStyle(
                              color: Colors.white,
                              fontSize: 9,
                              fontWeight: FontWeight.bold,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
            ),

            // Descriptor text summary
            Padding(
              padding: const EdgeInsets.all(10.0),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    item.title,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 12,
                      fontWeight: FontWeight.bold,
                      height: 1.3,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Row(
                    children: [
                      const Icon(Icons.star, color: Colors.amber, size: 10),
                      const SizedBox(width: 4),
                      Text(
                        "by ${item.curatorName}",
                        style: TextStyle(
                          color: Colors.white.withOpacity(0.4),
                          fontSize: 10,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  /// Empty search results fallbacks
  Widget _buildNoResultsState() {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24.0),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Container(
              padding: const EdgeInsets.all(20),
              decoration: BoxDecoration(
                color: LoveogramColors.surface,
                shape: BoxShape.circle,
                border: Border.all(color: LoveogramColors.border),
              ),
              child: const Text("🔍", style: TextStyle(fontSize: 40)),
            ),
            const SizedBox(height: 20),
            const Text(
              "No Lovers' Sparks Found",
              style: TextStyle(
                color: Colors.white,
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 8),
            Text(
              "No diaries or curators match the term \"$_searchQuery\". Type lightweight words or try category tags above!",
              style: TextStyle(
                color: Colors.white.withOpacity(0.6),
                fontSize: 12,
                height: 1.5,
              ),
              textAlign: TextAlign.center,
            ),
          ],
        ),
      ),
    );
  }
}

/// Simple helper to achieve safe, accessible tap responses with custom ripples
class IncwellTouchFeedback extends StatelessWidget {
  final Widget child;
  final VoidCallback onTap;

  const IncwellTouchFeedback({
    super.key,
    required this.child,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(20),
        splashColor: LoveogramColors.rose.withOpacity(0.15),
        highlightColor: LoveogramColors.rose.withOpacity(0.05),
        child: child,
      ),
    );
  }
}
