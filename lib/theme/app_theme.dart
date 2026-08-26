import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

import 'app_colors.dart';

class AppTheme {
  const AppTheme._();

  static ThemeData get dark {
    final base = ThemeData.dark(useMaterial3: true);
    final outfitFamily = GoogleFonts.outfit().fontFamily;
    final textTheme = GoogleFonts.dmSansTextTheme(base.textTheme).apply(
      bodyColor: AppColors.textPrimary,
      displayColor: AppColors.textPrimary,
    );

    final headingTextTheme = textTheme.copyWith(
      displayLarge: textTheme.displayLarge?.copyWith(
        fontFamily: outfitFamily,
        fontWeight: FontWeight.w700,
      ),
      displayMedium: textTheme.displayMedium?.copyWith(
        fontFamily: outfitFamily,
        fontWeight: FontWeight.w700,
      ),
      displaySmall: textTheme.displaySmall?.copyWith(
        fontFamily: outfitFamily,
        fontWeight: FontWeight.w700,
      ),
      headlineLarge: textTheme.headlineLarge?.copyWith(
        fontFamily: outfitFamily,
        fontWeight: FontWeight.w700,
      ),
      headlineMedium: textTheme.headlineMedium?.copyWith(
        fontFamily: outfitFamily,
        fontWeight: FontWeight.w700,
      ),
      headlineSmall: textTheme.headlineSmall?.copyWith(
        fontFamily: outfitFamily,
        fontWeight: FontWeight.w700,
      ),
      titleLarge: textTheme.titleLarge?.copyWith(
        fontFamily: outfitFamily,
        fontWeight: FontWeight.w600,
      ),
      titleMedium: textTheme.titleMedium?.copyWith(
        fontFamily: outfitFamily,
        fontWeight: FontWeight.w600,
      ),
    );

    final colorScheme =
        ColorScheme.fromSeed(
          seedColor: AppColors.accentPrimary,
          brightness: Brightness.dark,
        ).copyWith(
          primary: AppColors.accentPrimary,
          secondary: AppColors.accentMid,
          tertiary: AppColors.accentStrong,
          surface: AppColors.bgSurface,
          onPrimary: AppColors.bgDeep,
          onSurface: AppColors.textPrimary,
          outline: AppColors.borderSoft,
        );

    return base.copyWith(
      colorScheme: colorScheme,
      primaryColor: AppColors.accentPrimary,
      scaffoldBackgroundColor: AppColors.bgDeep,
      canvasColor: AppColors.bgDeep,
      cardColor: AppColors.bgPanel,
      dividerColor: AppColors.borderSoft,
      splashColor: AppColors.glass3,
      highlightColor: AppColors.glass3,
      textTheme: headingTextTheme,
      primaryTextTheme: headingTextTheme,
      appBarTheme: const AppBarTheme(
        backgroundColor: Colors.transparent,
        foregroundColor: AppColors.textPrimary,
        elevation: 0,
        scrolledUnderElevation: 0,
        centerTitle: false,
      ),
    );
  }
}
