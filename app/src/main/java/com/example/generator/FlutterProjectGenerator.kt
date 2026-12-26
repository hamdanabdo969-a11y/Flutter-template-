package com.example.generator

import com.example.model.ArchitectureStyle
import com.example.model.GeneratedFile
import com.example.model.RoutingStrategy
import com.example.model.StateManagement
import com.example.model.TemplateConfig
import com.example.model.TemplateModule

object FlutterProjectGenerator {

    fun generateProject(config: TemplateConfig): List<GeneratedFile> {
        val safePackage = sanitizePackageName(config.packageName)
        val normalizedConfig = config.copy(packageName = safePackage)
        val files = mutableListOf<GeneratedFile>()

        files += buildPubspecYaml(normalizedConfig)
        files += buildAnalysisOptions()
        files += buildReadme(normalizedConfig)
        files += buildMainDart(normalizedConfig)
        files += buildAppDart(normalizedConfig)
        files += buildAppConstants(normalizedConfig)
        files += buildAppTheme(normalizedConfig)
        files += buildAppRouter(normalizedConfig)
        files += buildApiClient(normalizedConfig)
        files += buildAppCardWidget()
        files += buildPrimaryButtonWidget()
        files += buildMainShellScreen(normalizedConfig)
        files += FlutterFeatureFilesGenerator.generateFeatureFiles(normalizedConfig)

        return files
    }

    fun sanitizePackageName(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9_]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
        return if (cleaned.isEmpty() || cleaned.first().isDigit()) "my_flutter_system" else cleaned
    }

    fun buildAsciiTree(files: List<GeneratedFile>, packageName: String): String {
        val sb = StringBuilder()
        sb.appendLine("${sanitizePackageName(packageName)}/")
        val grouped = files.groupBy { it.folder }.toSortedMap()
        grouped.forEach { (folder, folderFiles) ->
            if (folder != ".") {
                sb.appendLine("├── $folder/")
                folderFiles.forEachIndexed { idx, file ->
                    val prefix = if (idx == folderFiles.lastIndex) "│   └──" else "│   ├──"
                    sb.appendLine("$prefix ${file.fileName}")
                }
            } else {
                folderFiles.forEach { file ->
                    sb.appendLine("├── ${file.fileName}")
                }
            }
        }
        return sb.toString().trimEnd()
    }

    private fun buildPubspecYaml(config: TemplateConfig): GeneratedFile {
        val routingDep = if (config.routing == RoutingStrategy.GO_ROUTER) {
            "  ${config.routing.packageLine}\n"
        } else {
            ""
        }
        val content = """
name: ${config.packageName}
description: "${config.appNameAr} — ${config.appNameEn} (${config.preset.titleAr}) built from Universal Flutter Template."
publish_to: 'none'
version: 1.0.0+1

environment:
  sdk: '>=3.5.0 <4.0.0'

dependencies:
  flutter:
    sdk: flutter
  flutter_localizations:
    sdk: flutter
  ${config.stateManagement.packageLine}
$routingDep  dio: ^5.7.0
  shared_preferences: ^2.3.3
  google_fonts: ^6.2.1

dev_dependencies:
  flutter_test:
    sdk: flutter
  flutter_lints: ^5.0.0

flutter:
  uses-material-design: true
        """.trimIndent()

        return GeneratedFile(
            path = "pubspec.yaml",
            folder = ".",
            fileName = "pubspec.yaml",
            language = "yaml",
            descriptionAr = "ملف تعريف المشروع والحزم المعتمدة (${config.stateManagement.titleAr} + ${config.routing.titleAr})",
            content = content
        )
    }

    private fun buildAnalysisOptions(): GeneratedFile = GeneratedFile(
        path = "analysis_options.yaml",
        folder = ".",
        fileName = "analysis_options.yaml",
        language = "yaml",
        descriptionAr = "قواعد فحص جودة كود Dart الصارمة (Flutter Lints)",
        content = """
include: package:flutter_lints/flutter.yaml

linter:
  rules:
    prefer_const_constructors: true
    prefer_const_declarations: true
    prefer_final_locals: true
    avoid_print: true
    always_declare_return_types: true
        """.trimIndent()
    )

    private fun buildReadme(config: TemplateConfig): GeneratedFile {
        val content = """
# ${config.appNameAr} (${config.appNameEn})

قالب مشروع **Flutter & Dart** جاهز وقابل للتطوير ليصبح أي نظام متكامل.

## الإعدادات المختارة
- **النظام:** ${config.preset.titleAr}
- **المعمارية:** ${config.architecture.titleEn}
- **إدارة الحالة:** ${config.stateManagement.titleAr}
- **التوجيه:** ${config.routing.titleAr}
- **اللون الرئيسي:** `${config.brandSwatch.hex}`
- **الاتجاه الافتراضي:** ${if (config.rtlArabicDefault) "العربية (RTL)" else "English (LTR)"}

## التشغيل السريع
```bash
flutter create . --org com.example --project-name ${config.packageName}
flutter pub get
flutter run
```

## تخصيص القالب لنظامك
1. عدّل الثوابت ورابط الـ API في `lib/core/constants/app_constants.dart`.
2. عدّل الألوان والخطوط من `lib/core/theme/app_theme.dart`.
3. أضف أي وحدة جديدة داخل مجلد الميزات وسجّل مسارها في `lib/core/router/app_router.dart`.
        """.trimIndent()

        return GeneratedFile(
            path = "README.md",
            folder = ".",
            fileName = "README.md",
            language = "markdown",
            descriptionAr = "دليل تشغيل وتخصيص القالب خطوة بخطوة",
            content = content
        )
    }

    private fun buildMainDart(config: TemplateConfig): GeneratedFile {
        val wrappedApp = when (config.stateManagement) {
            StateManagement.RIVERPOD -> "const ProviderScope(child: AppRoot())"
            StateManagement.BLOC -> "const AppRoot()"
            StateManagement.PROVIDER -> "const AppRoot()"
        }
        val stateImport = if (config.stateManagement == StateManagement.RIVERPOD) {
            "${config.stateManagement.importLine}\n"
        } else {
            ""
        }

        val content = """
import 'package:flutter/material.dart';
${stateImport}import 'app.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  runApp($wrappedApp);
}
        """.trimIndent()

        return GeneratedFile(
            path = "lib/main.dart",
            folder = "lib",
            fileName = "main.dart",
            language = "dart",
            descriptionAr = "نقطة انطلاق التطبيق وتهيئة إدارة الحالة",
            content = content
        )
    }

    private fun buildAppDart(config: TemplateConfig): GeneratedFile {
        val localeLine = if (config.rtlArabicDefault) {
            "locale: const Locale('ar'),"
        } else {
            "locale: const Locale('en'),"
        }
        val themeModeDefault = if (config.darkThemeDefault) "ThemeMode.dark" else "ThemeMode.light"

        val materialAppBody = if (config.routing == RoutingStrategy.GO_ROUTER) {
            """
    return MaterialApp.router(
      debugShowCheckedModeBanner: false,
      title: '${config.appNameAr}',
      $localeLine
      supportedLocales: const [Locale('ar'), Locale('en')],
      localizationsDelegates: const [
        GlobalMaterialLocalizations.delegate,
        GlobalWidgetsLocalizations.delegate,
        GlobalCupertinoLocalizations.delegate,
      ],
      theme: AppTheme.light,
      darkTheme: AppTheme.dark,
      themeMode: _themeMode,
      routerConfig: buildAppRouter(
        isDarkMode: _themeMode == ThemeMode.dark,
        onToggleTheme: _toggleTheme,
      ),
    );
            """.trimIndent()
        } else {
            """
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: '${config.appNameAr}',
      $localeLine
      supportedLocales: const [Locale('ar'), Locale('en')],
      localizationsDelegates: const [
        GlobalMaterialLocalizations.delegate,
        GlobalWidgetsLocalizations.delegate,
        GlobalCupertinoLocalizations.delegate,
      ],
      theme: AppTheme.light,
      darkTheme: AppTheme.dark,
      themeMode: _themeMode,
      initialRoute: AppRoutes.initial,
      routes: buildAppRoutes(
        isDarkMode: _themeMode == ThemeMode.dark,
        onToggleTheme: _toggleTheme,
      ),
    );
            """.trimIndent()
        }

        val content = """
import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'core/router/app_router.dart';
import 'core/theme/app_theme.dart';

class AppRoot extends StatefulWidget {
  const AppRoot({super.key});

  @override
  State<AppRoot> createState() => _AppRootState();
}

class _AppRootState extends State<AppRoot> {
  ThemeMode _themeMode = $themeModeDefault;

  void _toggleTheme(bool isDark) {
    setState(() => _themeMode = isDark ? ThemeMode.dark : ThemeMode.light);
  }

  @override
  Widget build(BuildContext context) {
$materialAppBody
  }
}
        """.trimIndent()

        return GeneratedFile(
            path = "lib/app.dart",
            folder = "lib",
            fileName = "app.dart",
            language = "dart",
            descriptionAr = "الجذر الرئيسي للتطبيق مع إعداد اللغة العربية RTL والثيم والتوجيه",
            content = content
        )
    }

    private fun buildAppConstants(config: TemplateConfig): GeneratedFile = GeneratedFile(
        path = "lib/core/constants/app_constants.dart",
        folder = "lib/core/constants",
        fileName = "app_constants.dart",
        language = "dart",
        descriptionAr = "ثوابت النظام ورابط الـ API وإعدادات المهلة الزمنية",
        content = """
abstract final class AppConstants {
  static const String appNameAr = '${config.appNameAr}';
  static const String appNameEn = '${config.appNameEn}';
  static const String packageName = '${config.packageName}';
  static const String apiBaseUrl = '${config.apiBaseUrl}';
  static const Duration connectTimeout = Duration(seconds: 20);
  static const Duration receiveTimeout = Duration(seconds: 20);
}
        """.trimIndent()
    )

    private fun buildAppTheme(config: TemplateConfig): GeneratedFile = GeneratedFile(
        path = "lib/core/theme/app_theme.dart",
        folder = "lib/core/theme",
        fileName = "app_theme.dart",
        language = "dart",
        descriptionAr = "نظام الألوان الموحّد Material 3 وخط Cairo والوضعين الفاتح والداكن",
        content = """
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

abstract final class AppTheme {
  static const Color seedColor = Color(${config.brandSwatch.hex});

  static ThemeData get light => _buildTheme(Brightness.light);
  static ThemeData get dark => _buildTheme(Brightness.dark);

  static ThemeData _buildTheme(Brightness brightness) {
    final scheme = ColorScheme.fromSeed(
      seedColor: seedColor,
      brightness: brightness,
    );

    return ThemeData(
      useMaterial3: ${config.useMaterial3},
      colorScheme: scheme,
      textTheme: GoogleFonts.cairoTextTheme(
        brightness == Brightness.dark
            ? ThemeData.dark().textTheme
            : ThemeData.light().textTheme,
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        border: OutlineInputBorder(
          borderRadius: BorderRadius.circular(14),
        ),
      ),
      cardTheme: CardThemeData(
        elevation: 0,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(18),
          side: BorderSide(color: scheme.outlineVariant),
        ),
      ),
    );
  }
}
        """.trimIndent()
    )

    private fun buildAppRouter(config: TemplateConfig): GeneratedFile {
        val rootDir = if (config.architecture == ArchitectureStyle.MVVM) "modules" else "features"
        val hasOnboarding = TemplateModule.ONBOARDING in config.enabledModules
        val hasAuth = TemplateModule.AUTH in config.enabledModules
        val initialRoute = when {
            hasOnboarding -> "/onboarding"
            hasAuth -> "/login"
            else -> "/dashboard"
        }

        val imports = buildString {
            appendLine("import 'package:flutter/material.dart';")
            if (config.routing == RoutingStrategy.GO_ROUTER) {
                appendLine("import 'package:go_router/go_router.dart';")
            }
            if (hasOnboarding) {
                appendLine("import '../../$rootDir/onboarding/presentation/onboarding_screen.dart';")
            }
            if (hasAuth) {
                appendLine("import '../../$rootDir/auth/presentation/login_screen.dart';")
            }
            appendLine("import '../widgets/main_shell_screen.dart';")
        }

        val body = if (config.routing == RoutingStrategy.GO_ROUTER) {
            buildString {
                appendLine(imports)
                appendLine("GoRouter buildAppRouter({")
                appendLine("  required bool isDarkMode,")
                appendLine("  required ValueChanged<bool> onToggleTheme,")
                appendLine("}) {")
                appendLine("  return GoRouter(")
                appendLine("    initialLocation: '$initialRoute',")
                appendLine("    routes: [")
                if (hasOnboarding) {
                    appendLine("      GoRoute(path: '/onboarding', builder: (_, __) => const OnboardingScreen()),")
                }
                if (hasAuth) {
                    appendLine("      GoRoute(path: '/login', builder: (_, __) => const LoginScreen()),")
                }
                appendLine("      GoRoute(")
                appendLine("        path: '/dashboard',")
                appendLine("        builder: (_, __) => MainShellScreen(")
                appendLine("          isDarkMode: isDarkMode,")
                appendLine("          onToggleTheme: onToggleTheme,")
                appendLine("        ),")
                appendLine("      ),")
                appendLine("    ],")
                appendLine("  );")
                append("}")
            }
        } else {
            buildString {
                appendLine(imports)
                appendLine("abstract final class AppRoutes {")
                appendLine("  static const String initial = '$initialRoute';")
                appendLine("}")
                appendLine()
                appendLine("Map<String, WidgetBuilder> buildAppRoutes({")
                appendLine("  required bool isDarkMode,")
                appendLine("  required ValueChanged<bool> onToggleTheme,")
                appendLine("}) {")
                appendLine("  return {")
                if (hasOnboarding) {
                    appendLine("    '/onboarding': (_) => const OnboardingScreen(),")
                }
                if (hasAuth) {
                    appendLine("    '/login': (_) => const LoginScreen(),")
                }
                appendLine("    '/dashboard': (_) => MainShellScreen(isDarkMode: isDarkMode, onToggleTheme: onToggleTheme),")
                appendLine("  };")
                append("}")
            }
        }

        return GeneratedFile(
            path = "lib/core/router/app_router.dart",
            folder = "lib/core/router",
            fileName = "app_router.dart",
            language = "dart",
            descriptionAr = "إدارة المسارات والتنقل بين الشاشات (${config.routing.titleAr})",
            content = body
        )
    }

    private fun buildApiClient(config: TemplateConfig): GeneratedFile = GeneratedFile(
        path = "lib/core/network/api_client.dart",
        folder = "lib/core/network",
        fileName = "api_client.dart",
        language = "dart",
        descriptionAr = "عميل الشبكة المركزي باستخدام Dio مع اعتراض التوكن والأخطاء",
        content = """
import 'package:dio/dio.dart';
import '../constants/app_constants.dart';

class ApiClient {
  ApiClient({String? authToken})
      : _dio = Dio(
          BaseOptions(
            baseUrl: AppConstants.apiBaseUrl,
            connectTimeout: AppConstants.connectTimeout,
            receiveTimeout: AppConstants.receiveTimeout,
            headers: {
              'Accept': 'application/json',
              if (authToken != null) 'Authorization': 'Bearer ${'$'}authToken',
            },
          ),
        );

  final Dio _dio;

  Future<Response<T>> get<T>(String path, {Map<String, dynamic>? query}) =>
      _dio.get<T>(path, queryParameters: query);

  Future<Response<T>> post<T>(String path, {Object? data}) =>
      _dio.post<T>(path, data: data);

  Future<Response<T>> put<T>(String path, {Object? data}) =>
      _dio.put<T>(path, data: data);

  Future<Response<T>> delete<T>(String path) => _dio.delete<T>(path);
}
        """.trimIndent()
    )

    private fun buildAppCardWidget(): GeneratedFile = GeneratedFile(
        path = "lib/core/widgets/app_card.dart",
        folder = "lib/core/widgets",
        fileName = "app_card.dart",
        language = "dart",
        descriptionAr = "مكوّن بطاقة موحّد وقابل لإعادة الاستخدام في كامل المشروع",
        content = """
import 'package:flutter/material.dart';

class AppCard extends StatelessWidget {
  const AppCard({
    super.key,
    required this.child,
    this.padding = const EdgeInsets.all(16),
  });

  final Widget child;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: EdgeInsets.zero,
      child: Padding(
        padding: padding,
        child: child,
      ),
    );
  }
}
        """.trimIndent()
    )

    private fun buildPrimaryButtonWidget(): GeneratedFile = GeneratedFile(
        path = "lib/core/widgets/app_primary_button.dart",
        folder = "lib/core/widgets",
        fileName = "app_primary_button.dart",
        language = "dart",
        descriptionAr = "زر أساسي موحّد مع حالة التحميل المدمجة",
        content = """
import 'package:flutter/material.dart';

class AppPrimaryButton extends StatelessWidget {
  const AppPrimaryButton({
    super.key,
    required this.label,
    required this.onPressed,
    this.isLoading = false,
  });

  final String label;
  final VoidCallback? onPressed;
  final bool isLoading;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 52,
      width: double.infinity,
      child: FilledButton(
        onPressed: isLoading ? null : onPressed,
        child: isLoading
            ? const SizedBox(
                width: 22,
                height: 22,
                child: CircularProgressIndicator(strokeWidth: 2.4),
              )
            : Text(label, style: const TextStyle(fontWeight: FontWeight.bold)),
      ),
    );
  }
}
        """.trimIndent()
    )

    private fun buildMainShellScreen(config: TemplateConfig): GeneratedFile {
        val rootDir = if (config.architecture == ArchitectureStyle.MVVM) "modules" else "features"
        val entityClass = config.preset.entityDartClass
        val entityFile = config.preset.entityDartFile
        val hasNotifications = TemplateModule.NOTIFICATIONS in config.enabledModules
        val hasSettings = TemplateModule.SETTINGS in config.enabledModules

        val imports = buildString {
            appendLine("import 'package:flutter/material.dart';")
            appendLine("import '../../$rootDir/dashboard/presentation/dashboard_screen.dart';")
            appendLine("import '../../$rootDir/${entityFile}s/presentation/${entityFile}_list_screen.dart';")
            if (hasNotifications) {
                appendLine("import '../../$rootDir/notifications/presentation/notifications_screen.dart';")
            }
            if (hasSettings) {
                appendLine("import '../../$rootDir/settings/presentation/settings_screen.dart';")
            }
        }

        val pages = buildString {
            appendLine("      const DashboardScreen(),")
            appendLine("      const ${entityClass}ListScreen(),")
            if (hasNotifications) appendLine("      const NotificationsScreen(),")
            if (hasSettings) {
                appendLine("      SettingsScreen(isDarkMode: widget.isDarkMode, onToggleTheme: widget.onToggleTheme),")
            }
        }

        val destinations = buildString {
            appendLine("          const NavigationDestination(icon: Icon(Icons.dashboard_outlined), selectedIcon: Icon(Icons.dashboard_rounded), label: 'الرئيسية'),")
            appendLine("          const NavigationDestination(icon: Icon(Icons.inventory_2_outlined), selectedIcon: Icon(Icons.inventory_2_rounded), label: '${config.preset.entityPluralAr}'),")
            if (hasNotifications) {
                appendLine("          const NavigationDestination(icon: Icon(Icons.notifications_outlined), selectedIcon: Icon(Icons.notifications_rounded), label: 'الإشعارات'),")
            }
            if (hasSettings) {
                appendLine("          const NavigationDestination(icon: Icon(Icons.settings_outlined), selectedIcon: Icon(Icons.settings_rounded), label: 'الإعدادات'),")
            }
        }

        val content = """
$imports
class MainShellScreen extends StatefulWidget {
  const MainShellScreen({
    super.key,
    required this.isDarkMode,
    required this.onToggleTheme,
  });

  final bool isDarkMode;
  final ValueChanged<bool> onToggleTheme;

  @override
  State<MainShellScreen> createState() => _MainShellScreenState();
}

class _MainShellScreenState extends State<MainShellScreen> {
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    final pages = <Widget>[
$pages    ];

    return Scaffold(
      body: IndexedStack(index: _index, children: pages),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (value) => setState(() => _index = value),
        destinations: const [
$destinations        ],
      ),
    );
  }
}
        """.trimIndent()

        return GeneratedFile(
            path = "lib/core/widgets/main_shell_screen.dart",
            folder = "lib/core/widgets",
            fileName = "main_shell_screen.dart",
            language = "dart",
            descriptionAr = "الهيكل الرئيسي للتطبيق مع شريط التنقل السفلي Material 3",
            content = content
        )
    }
}
