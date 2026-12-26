package com.example.generator

import com.example.model.ArchitectureStyle
import com.example.model.GeneratedFile
import com.example.model.StateManagement
import com.example.model.TemplateConfig
import com.example.model.TemplateModule

object FlutterFeatureFilesGenerator {

    fun generateFeatureFiles(config: TemplateConfig): List<GeneratedFile> {
        val files = mutableListOf<GeneratedFile>()
        val entityClass = config.preset.entityDartClass
        val entityFile = config.preset.entityDartFile
        val folderPrefix = when (config.architecture) {
            ArchitectureStyle.CLEAN_ARCH -> "lib/features"
            ArchitectureStyle.FEATURE_FIRST -> "lib/features"
            ArchitectureStyle.MVVM -> "lib/modules"
        }

        if (TemplateModule.ONBOARDING in config.enabledModules) {
            files += buildOnboardingFile(config, folderPrefix)
        }
        if (TemplateModule.AUTH in config.enabledModules) {
            files += buildAuthFiles(config, folderPrefix)
        }
        files += buildDashboardFile(config, folderPrefix)
        files += buildEntityFeatureFiles(config, folderPrefix, entityClass, entityFile)

        if (TemplateModule.NOTIFICATIONS in config.enabledModules) {
            files += buildNotificationsFile(config, folderPrefix)
        }
        if (TemplateModule.SETTINGS in config.enabledModules) {
            files += buildSettingsFile(config, folderPrefix)
        }

        return files
    }

    private fun buildOnboardingFile(config: TemplateConfig, root: String): GeneratedFile {
        val nextRoute = if (TemplateModule.AUTH in config.enabledModules) "/login" else "/dashboard"
        val navCall = if (config.routing.name == "GO_ROUTER") {
            "context.go('$nextRoute')"
        } else {
            "Navigator.of(context).pushReplacementNamed('$nextRoute')"
        }
        val routerImport = if (config.routing.name == "GO_ROUTER") {
            "import 'package:go_router/go_router.dart';\n"
        } else {
            ""
        }

        val content = """
import 'package:flutter/material.dart';
${routerImport}import '../../../core/widgets/app_primary_button.dart';

class OnboardingScreen extends StatefulWidget {
  const OnboardingScreen({super.key});

  @override
  State<OnboardingScreen> createState() => _OnboardingScreenState();
}

class _OnboardingScreenState extends State<OnboardingScreen> {
  final PageController _controller = PageController();
  int _currentIndex = 0;

  final _slides = const [
    (
      icon: Icons.layers_rounded,
      title: 'مرحباً بك في ${config.appNameAr}',
      subtitle: 'بنية مرنة وجاهزة للتخصيص لتناسب متطلبات نظامك بكل احترافية.',
    ),
    (
      icon: Icons.bolt_rounded,
      title: 'إدارة متكاملة لـ ${config.preset.entityPluralAr}',
      subtitle: 'بحث فوري، فلاتر ذكية، وإضافة وتعديل السجلات بتجربة سلسة.',
    ),
    (
      icon: Icons.palette_outlined,
      title: 'ثيم موحّد ودعم كامل للعربية',
      subtitle: 'يدعم الوضع الداكن والفاتح مع اتجاه RTL و Material 3.',
    ),
  ];

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            children: [
              Align(
                alignment: AlignmentDirectional.centerEnd,
                child: TextButton(
                  onPressed: () => $navCall,
                  child: const Text('تخطي'),
                ),
              ),
              Expanded(
                child: PageView.builder(
                  controller: _controller,
                  itemCount: _slides.length,
                  onPageChanged: (i) => setState(() => _currentIndex = i),
                  itemBuilder: (context, index) {
                    final slide = _slides[index];
                    return Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Container(
                          width: 112,
                          height: 112,
                          decoration: BoxDecoration(
                            color: colors.primaryContainer,
                            borderRadius: BorderRadius.circular(32),
                          ),
                          child: Icon(slide.icon, size: 54, color: colors.primary),
                        ),
                        const SizedBox(height: 32),
                        Text(
                          slide.title,
                          textAlign: TextAlign.center,
                          style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                                fontWeight: FontWeight.bold,
                              ),
                        ),
                        const SizedBox(height: 12),
                        Text(
                          slide.subtitle,
                          textAlign: TextAlign.center,
                          style: Theme.of(context).textTheme.bodyLarge?.copyWith(
                                color: colors.onSurfaceVariant,
                              ),
                        ),
                      ],
                    );
                  },
                ),
              ),
              Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: List.generate(_slides.length, (i) {
                  final active = i == _currentIndex;
                  return AnimatedContainer(
                    duration: const Duration(milliseconds: 220),
                    margin: const EdgeInsets.symmetric(horizontal: 4),
                    height: 8,
                    width: active ? 28 : 8,
                    decoration: BoxDecoration(
                      color: active ? colors.primary : colors.outlineVariant,
                      borderRadius: BorderRadius.circular(99),
                    ),
                  );
                }),
              ),
              const SizedBox(height: 24),
              AppPrimaryButton(
                label: _currentIndex == _slides.length - 1 ? 'ابدأ الآن' : 'التالي',
                onPressed: () {
                  if (_currentIndex < _slides.length - 1) {
                    _controller.nextPage(
                      duration: const Duration(milliseconds: 280),
                      curve: Curves.easeOutCubic,
                    );
                  } else {
                    $navCall;
                  }
                },
              ),
            ],
          ),
        ),
      ),
    );
  }
}
        """.trimIndent()

        return GeneratedFile(
            path = "$root/onboarding/presentation/onboarding_screen.dart",
            folder = "$root/onboarding/presentation",
            fileName = "onboarding_screen.dart",
            language = "dart",
            descriptionAr = "شاشات الترحيب متعددة الشرائح مع مؤشر تقدم وانتقال تلقائي",
            content = content
        )
    }

    private fun buildAuthFiles(config: TemplateConfig, root: String): List<GeneratedFile> {
        val navCall = if (config.routing.name == "GO_ROUTER") {
            "context.go('/dashboard')"
        } else {
            "Navigator.of(context).pushReplacementNamed('/dashboard')"
        }
        val routerImport = if (config.routing.name == "GO_ROUTER") {
            "import 'package:go_router/go_router.dart';\n"
        } else {
            ""
        }

        val screenContent = """
import 'package:flutter/material.dart';
${routerImport}import '../../../core/widgets/app_primary_button.dart';

class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _formKey = GlobalKey<FormState>();
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();
  bool _obscurePassword = true;
  bool _isRegisterMode = false;
  bool _isLoading = false;

  @override
  void dispose() {
    _emailController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _isLoading = true);
    await Future<void>.delayed(const Duration(milliseconds: 600));
    if (!mounted) return;
    setState(() => _isLoading = false);
    $navCall;
  }

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Scaffold(
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 440),
              child: Form(
                key: _formKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Icon(Icons.shield_outlined, size: 52, color: colors.primary),
                    const SizedBox(height: 16),
                    Text(
                      _isRegisterMode ? 'إنشاء حساب في ${config.appNameAr}' : 'تسجيل الدخول إلى ${config.appNameAr}',
                      textAlign: TextAlign.center,
                      style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                            fontWeight: FontWeight.bold,
                          ),
                    ),
                    const SizedBox(height: 24),
                    TextFormField(
                      controller: _emailController,
                      keyboardType: TextInputType.emailAddress,
                      decoration: const InputDecoration(
                        labelText: 'البريد الإلكتروني',
                        prefixIcon: Icon(Icons.email_outlined),
                      ),
                      validator: (v) =>
                          (v == null || !v.contains('@')) ? 'أدخل بريداً إلكترونياً صحيحاً' : null,
                    ),
                    const SizedBox(height: 16),
                    TextFormField(
                      controller: _passwordController,
                      obscureText: _obscurePassword,
                      decoration: InputDecoration(
                        labelText: 'كلمة المرور',
                        prefixIcon: const Icon(Icons.lock_outline),
                        suffixIcon: IconButton(
                          onPressed: () => setState(() => _obscurePassword = !_obscurePassword),
                          icon: Icon(
                            _obscurePassword ? Icons.visibility_outlined : Icons.visibility_off_outlined,
                          ),
                        ),
                      ),
                      validator: (v) =>
                          (v == null || v.length < 6) ? 'يجب أن تكون 6 أحرف على الأقل' : null,
                    ),
                    const SizedBox(height: 24),
                    AppPrimaryButton(
                      label: _isRegisterMode ? 'إنشاء الحساب' : 'دخول للنظام',
                      isLoading: _isLoading,
                      onPressed: _submit,
                    ),
                    const SizedBox(height: 12),
                    TextButton(
                      onPressed: () => setState(() => _isRegisterMode = !_isRegisterMode),
                      child: Text(
                        _isRegisterMode
                            ? 'لديك حساب بالفعل؟ تسجيل الدخول'
                            : 'مستخدم جديد؟ إنشاء حساب جديد',
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
        """.trimIndent()

        return listOf(
            GeneratedFile(
                path = "$root/auth/presentation/login_screen.dart",
                folder = "$root/auth/presentation",
                fileName = "login_screen.dart",
                language = "dart",
                descriptionAr = "واجهة تسجيل الدخول وإنشاء الحساب مع التحقق من الحقول",
                content = screenContent
            )
        )
    }

    private fun buildDashboardFile(config: TemplateConfig, root: String): GeneratedFile {
        val kpiEntries = config.preset.kpiLabelsAr.indices.joinToString("\n") { idx ->
            "    (label: '${config.preset.kpiLabelsAr[idx]}', value: '${config.preset.kpiValues[idx]}', trend: '${config.preset.kpiTrends[idx]}'),"
        }

        val content = """
import 'package:flutter/material.dart';
import '../../../core/widgets/app_card.dart';

class DashboardScreen extends StatelessWidget {
  const DashboardScreen({super.key});

  static const _kpis = [
$kpiEntries
  ];

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Scaffold(
      appBar: AppBar(
        title: const Text('${config.appNameAr}'),
        actions: [
          IconButton(
            tooltip: 'تحديث البيانات',
            onPressed: () {},
            icon: const Icon(Icons.refresh_rounded),
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          AppCard(
            child: Row(
              children: [
                CircleAvatar(
                  radius: 26,
                  backgroundColor: colors.primaryContainer,
                  child: Icon(Icons.dashboard_customize_rounded, color: colors.primary),
                ),
                const SizedBox(width: 14),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'ملخص ${config.preset.titleAr}',
                        style: Theme.of(context).textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.bold,
                            ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        'جميع الوحدات جاهزة للتوسع والربط بالخادم',
                        style: Theme.of(context).textTheme.bodySmall?.copyWith(
                              color: colors.onSurfaceVariant,
                            ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          GridView.builder(
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            itemCount: _kpis.length,
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: 2,
              mainAxisSpacing: 12,
              crossAxisSpacing: 12,
              childAspectRatio: 1.45,
            ),
            itemBuilder: (context, index) {
              final kpi = _kpis[index];
              return AppCard(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      kpi.label,
                      style: Theme.of(context).textTheme.labelMedium?.copyWith(
                            color: colors.onSurfaceVariant,
                          ),
                    ),
                    Text(
                      kpi.value,
                      style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                            fontWeight: FontWeight.bold,
                          ),
                    ),
                    Text(
                      kpi.trend,
                      style: Theme.of(context).textTheme.labelSmall?.copyWith(
                            color: colors.primary,
                            fontWeight: FontWeight.w600,
                          ),
                    ),
                  ],
                ),
              );
            },
          ),
        ],
      ),
    );
  }
}
        """.trimIndent()

        return GeneratedFile(
            path = "$root/dashboard/presentation/dashboard_screen.dart",
            folder = "$root/dashboard/presentation",
            fileName = "dashboard_screen.dart",
            language = "dart",
            descriptionAr = "لوحة التحكم الرئيسية ببطاقات المؤشرات KPIs وتخطيط متجاوب",
            content = content
        )
    }

    private fun buildEntityFeatureFiles(
        config: TemplateConfig,
        root: String,
        entityClass: String,
        entityFile: String
    ): List<GeneratedFile> {
        val result = mutableListOf<GeneratedFile>()
        val featureDir = "$root/${entityFile}s"
        val modelSubDir = if (config.architecture == ArchitectureStyle.CLEAN_ARCH) "domain/entities" else "models"
        val repoSubDir = if (config.architecture == ArchitectureStyle.CLEAN_ARCH) "data/repositories" else "data"

        val sampleDartRows = config.preset.sampleRecords.joinToString("\n") { rec ->
            "    $entityClass(id: '${rec.id}', title: '${rec.title}', category: '${rec.category}', status: '${rec.status}', metaValue: '${rec.metaValue}', details: '${rec.details}', isCompleted: ${rec.isCompleted}),"
        }

        // 1. Model / Entity
        result += GeneratedFile(
            path = "$featureDir/$modelSubDir/$entityFile.dart",
            folder = "$featureDir/$modelSubDir",
            fileName = "$entityFile.dart",
            language = "dart",
            descriptionAr = "نموذج البيانات الأساسي لـ ${config.preset.entitySingularAr} مع دعم JSON و copyWith",
            content = """
class $entityClass {
  const $entityClass({
    required this.id,
    required this.title,
    required this.category,
    required this.status,
    required this.metaValue,
    required this.details,
    this.isCompleted = false,
  });

  final String id;
  final String title;
  final String category;
  final String status;
  final String metaValue;
  final String details;
  final bool isCompleted;

  $entityClass copyWith({
    String? title,
    String? category,
    String? status,
    String? metaValue,
    String? details,
    bool? isCompleted,
  }) {
    return $entityClass(
      id: id,
      title: title ?? this.title,
      category: category ?? this.category,
      status: status ?? this.status,
      metaValue: metaValue ?? this.metaValue,
      details: details ?? this.details,
      isCompleted: isCompleted ?? this.isCompleted,
    );
  }

  factory $entityClass.fromJson(Map<String, dynamic> json) => $entityClass(
        id: json['id'] as String,
        title: json['title'] as String,
        category: json['category'] as String? ?? '',
        status: json['status'] as String? ?? '',
        metaValue: json['meta_value'] as String? ?? '',
        details: json['details'] as String? ?? '',
        isCompleted: json['is_completed'] as bool? ?? false,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'category': category,
        'status': status,
        'meta_value': metaValue,
        'details': details,
        'is_completed': isCompleted,
      };
}
            """.trimIndent()
        )

        // 2. Repository
        result += GeneratedFile(
            path = "$featureDir/$repoSubDir/${entityFile}_repository.dart",
            folder = "$featureDir/$repoSubDir",
            fileName = "${entityFile}_repository.dart",
            language = "dart",
            descriptionAr = "طبقة المستودع (Repository) القابلة للربط مع REST API أو Firebase",
            content = """
import '../$modelSubDir/$entityFile.dart';

abstract interface class ${entityClass}Repository {
  Future<List<$entityClass>> fetchAll();
  Future<$entityClass> create($entityClass item);
  Future<void> delete(String id);
}

class InMemory${entityClass}Repository implements ${entityClass}Repository {
  final List<$entityClass> _items = [
$sampleDartRows
  ];

  @override
  Future<List<$entityClass>> fetchAll() async => List.unmodifiable(_items);

  @override
  Future<$entityClass> create($entityClass item) async {
    _items.insert(0, item);
    return item;
  }

  @override
  Future<void> delete(String id) async {
    _items.removeWhere((item) => item.id == id);
  }
}
            """.trimIndent()
        )

        // 3. State Management Controller / Provider / Cubit
        val controllerFile = when (config.stateManagement) {
            StateManagement.RIVERPOD -> GeneratedFile(
                path = "$featureDir/presentation/${entityFile}_provider.dart",
                folder = "$featureDir/presentation",
                fileName = "${entityFile}_provider.dart",
                language = "dart",
                descriptionAr = "مزوّد Riverpod لإدارة حالة ${config.preset.entityPluralAr} والبحث والإضافة",
                content = """
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../$repoSubDir/${entityFile}_repository.dart';
import '../$modelSubDir/$entityFile.dart';

final ${entityFile}RepositoryProvider = Provider<${entityClass}Repository>(
  (ref) => InMemory${entityClass}Repository(),
);

class ${entityClass}Notifier extends Notifier<List<$entityClass>> {
  @override
  List<$entityClass> build() {
    _loadInitial();
    return const [];
  }

  Future<void> _loadInitial() async {
    state = await ref.read(${entityFile}RepositoryProvider).fetchAll();
  }

  Future<void> addItem(String title, String category, String metaValue) async {
    final newItem = $entityClass(
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      title: title,
      category: category,
      status: 'جديد',
      metaValue: metaValue,
      details: 'تمت إضافته من القالب القابل للتخصيص.',
    );
    await ref.read(${entityFile}RepositoryProvider).create(newItem);
    state = [newItem, ...state];
  }

  Future<void> removeItem(String id) async {
    await ref.read(${entityFile}RepositoryProvider).delete(id);
    state = state.where((e) => e.id != id).toList();
  }
}

final ${entityFile}ListProvider =
    NotifierProvider<${entityClass}Notifier, List<$entityClass>>(
  ${entityClass}Notifier.new,
);
                """.trimIndent()
            )

            StateManagement.BLOC -> GeneratedFile(
                path = "$featureDir/presentation/${entityFile}_cubit.dart",
                folder = "$featureDir/presentation",
                fileName = "${entityFile}_cubit.dart",
                language = "dart",
                descriptionAr = "Cubit لإدارة حالة ${config.preset.entityPluralAr} بنمط Bloc",
                content = """
import 'package:flutter_bloc/flutter_bloc.dart';
import '../$repoSubDir/${entityFile}_repository.dart';
import '../$modelSubDir/$entityFile.dart';

class ${entityClass}Cubit extends Cubit<List<$entityClass>> {
  ${entityClass}Cubit(this._repository) : super(const []) {
    load();
  }

  final ${entityClass}Repository _repository;

  Future<void> load() async => emit(await _repository.fetchAll());

  Future<void> addItem(String title, String category, String metaValue) async {
    final item = $entityClass(
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      title: title,
      category: category,
      status: 'جديد',
      metaValue: metaValue,
      details: 'تم الإنشاء عبر ${entityClass}Cubit.',
    );
    await _repository.create(item);
    emit([item, ...state]);
  }

  Future<void> removeItem(String id) async {
    await _repository.delete(id);
    emit(state.where((e) => e.id != id).toList());
  }
}
                """.trimIndent()
            )

            StateManagement.PROVIDER -> GeneratedFile(
                path = "$featureDir/presentation/${entityFile}_controller.dart",
                folder = "$featureDir/presentation",
                fileName = "${entityFile}_controller.dart",
                language = "dart",
                descriptionAr = "ChangeNotifier لإدارة حالة ${config.preset.entityPluralAr} باستخدام Provider",
                content = """
import 'package:flutter/foundation.dart';
import '../$repoSubDir/${entityFile}_repository.dart';
import '../$modelSubDir/$entityFile.dart';

class ${entityClass}Controller extends ChangeNotifier {
  ${entityClass}Controller(this._repository) {
    load();
  }

  final ${entityClass}Repository _repository;
  List<$entityClass> _items = const [];
  List<$entityClass> get items => _items;

  Future<void> load() async {
    _items = await _repository.fetchAll();
    notifyListeners();
  }

  Future<void> addItem(String title, String category, String metaValue) async {
    final item = $entityClass(
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      title: title,
      category: category,
      status: 'جديد',
      metaValue: metaValue,
      details: 'تم الإنشاء عبر ${entityClass}Controller.',
    );
    await _repository.create(item);
    _items = [item, ..._items];
    notifyListeners();
  }

  Future<void> removeItem(String id) async {
    await _repository.delete(id);
    _items = _items.where((e) => e.id != id).toList();
    notifyListeners();
  }
}
                """.trimIndent()
            )
        }
        result += controllerFile

        // 4. CRUD List Screen
        val screenContent = """
import 'package:flutter/material.dart';
import '../$modelSubDir/$entityFile.dart';
import '../$repoSubDir/${entityFile}_repository.dart';
import '../../../core/widgets/app_card.dart';

class ${entityClass}ListScreen extends StatefulWidget {
  const ${entityClass}ListScreen({super.key});

  @override
  State<${entityClass}ListScreen> createState() => _${entityClass}ListScreenState();
}

class _${entityClass}ListScreenState extends State<${entityClass}ListScreen> {
  final _repository = InMemory${entityClass}Repository();
  List<$entityClass> _items = const [];
  String _query = '';

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final loaded = await _repository.fetchAll();
    if (mounted) setState(() => _items = loaded);
  }

  @override
  Widget build(BuildContext context) {
    final filtered = _items
        .where((e) => e.title.contains(_query) || e.category.contains(_query))
        .toList();

    return Scaffold(
      appBar: AppBar(title: const Text('إدارة ${config.preset.entityPluralAr}')),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () async {
          final created = $entityClass(
            id: DateTime.now().millisecondsSinceEpoch.toString(),
            title: '${config.preset.entitySingularAr} جديد #${'$'}{_items.length + 1}',
            category: '${config.preset.titleAr}',
            status: 'جديد',
            metaValue: 'مباشر',
            details: 'تمت إضافته مباشرة من شاشة القائمة.',
          );
          await _repository.create(created);
          _load();
        },
        icon: const Icon(Icons.add_rounded),
        label: const Text('إضافة ${config.preset.entitySingularAr}'),
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 12),
            child: SearchBar(
              hintText: 'ابحث في ${config.preset.entityPluralAr}…',
              leading: const Icon(Icons.search_rounded),
              onChanged: (value) => setState(() => _query = value),
            ),
          ),
          Expanded(
            child: ListView.separated(
              padding: const EdgeInsets.fromLTRB(16, 4, 16, 96),
              itemCount: filtered.length,
              separatorBuilder: (_, __) => const SizedBox(height: 10),
              itemBuilder: (context, index) {
                final item = filtered[index];
                return AppCard(
                  child: ListTile(
                    contentPadding: EdgeInsets.zero,
                    title: Text(item.title, style: const TextStyle(fontWeight: FontWeight.w600)),
                    subtitle: Text('${'$'}{item.category} • ${'$'}{item.status}'),
                    trailing: Chip(label: Text(item.metaValue)),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}
        """.trimIndent()

        result += GeneratedFile(
            path = "$featureDir/presentation/${entityFile}_list_screen.dart",
            folder = "$featureDir/presentation",
            fileName = "${entityFile}_list_screen.dart",
            language = "dart",
            descriptionAr = "شاشة عرض والبحث وإضافة ${config.preset.entityPluralAr} (CRUD)",
            content = screenContent
        )

        return result
    }

    private fun buildNotificationsFile(config: TemplateConfig, root: String): GeneratedFile {
        val sampleItems = config.preset.sampleNotifications.joinToString("\n") { n ->
            "    (title: '${n.title}', body: '${n.body}', time: '${n.timeLabel}'),"
        }

        val content = """
import 'package:flutter/material.dart';
import '../../../core/widgets/app_card.dart';

class NotificationsScreen extends StatelessWidget {
  const NotificationsScreen({super.key});

  static const _notifications = [
$sampleItems
  ];

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Scaffold(
      appBar: AppBar(title: const Text('مركز الإشعارات')),
      body: ListView.separated(
        padding: const EdgeInsets.all(16),
        itemCount: _notifications.length,
        separatorBuilder: (_, __) => const SizedBox(height: 10),
        itemBuilder: (context, index) {
          final n = _notifications[index];
          return AppCard(
            child: ListTile(
              contentPadding: EdgeInsets.zero,
              leading: CircleAvatar(
                backgroundColor: colors.primaryContainer,
                child: Icon(Icons.notifications_active_outlined, color: colors.primary),
              ),
              title: Text(n.title, style: const TextStyle(fontWeight: FontWeight.w600)),
              subtitle: Text(n.body),
              trailing: Text(n.time, style: Theme.of(context).textTheme.labelSmall),
            ),
          );
        },
      ),
    );
  }
}
        """.trimIndent()

        return GeneratedFile(
            path = "$root/notifications/presentation/notifications_screen.dart",
            folder = "$root/notifications/presentation",
            fileName = "notifications_screen.dart",
            language = "dart",
            descriptionAr = "شاشة مركز الإشعارات والتنبيهات الفورية",
            content = content
        )
    }

    private fun buildSettingsFile(config: TemplateConfig, root: String): GeneratedFile {
        val content = """
import 'package:flutter/material.dart';
import '../../../core/widgets/app_card.dart';

class SettingsScreen extends StatelessWidget {
  const SettingsScreen({
    super.key,
    required this.isDarkMode,
    required this.onToggleTheme,
  });

  final bool isDarkMode;
  final ValueChanged<bool> onToggleTheme;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('الإعدادات والملف الشخصي')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          AppCard(
            child: const ListTile(
              contentPadding: EdgeInsets.zero,
              leading: CircleAvatar(radius: 26, child: Icon(Icons.person_rounded)),
              title: Text('مدير النظام', style: TextStyle(fontWeight: FontWeight.bold)),
              subtitle: Text('admin@${config.packageName}.com'),
            ),
          ),
          const SizedBox(height: 16),
          AppCard(
            child: Column(
              children: [
                SwitchListTile(
                  contentPadding: EdgeInsets.zero,
                  title: const Text('الوضع الداكن'),
                  subtitle: const Text('تفعيل الثيم الليلي للتطبيق'),
                  value: isDarkMode,
                  onChanged: onToggleTheme,
                ),
                const Divider(),
                const ListTile(
                  contentPadding: EdgeInsets.zero,
                  leading: Icon(Icons.language_rounded),
                  title: Text('اللغة والاتجاه'),
                  trailing: Text('${if (config.rtlArabicDefault) "العربية (RTL)" else "English (LTR)"}'),
                ),
                const Divider(),
                const ListTile(
                  contentPadding: EdgeInsets.zero,
                  leading: Icon(Icons.info_outline_rounded),
                  title: Text('الإصدار'),
                  trailing: Text('v1.0.0'),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
        """.trimIndent()

        return GeneratedFile(
            path = "$root/settings/presentation/settings_screen.dart",
            folder = "$root/settings/presentation",
            fileName = "settings_screen.dart",
            language = "dart",
            descriptionAr = "شاشة الملف الشخصي وإعدادات الثيم واللغة",
            content = content
        )
    }
}
