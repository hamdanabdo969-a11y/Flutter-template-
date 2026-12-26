package com.example.model

import androidx.compose.ui.graphics.Color

enum class StudioTab {
    BUILDER,
    PREVIEW,
    CODE,
    GUIDE
}

enum class ArchitectureStyle(
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String
) {
    FEATURE_FIRST(
        titleAr = "Feature-First (بالوحدات)",
        titleEn = "Feature-First",
        descriptionAr = "تنظيم سريع وقابل للتوسع يجمع كل ميزة بملفاتها معاً"
    ),
    CLEAN_ARCH(
        titleAr = "Clean Architecture",
        titleEn = "Clean Architecture",
        descriptionAr = "فصل صارم إلى data / domain / presentation للأنظمة الكبرى"
    ),
    MVVM(
        titleAr = "MVVM Modular",
        titleEn = "MVVM Modular",
        descriptionAr = "نموذج واضح يربط الواجهات بـ ViewModels والخدمات"
    )
}

enum class StateManagement(
    val titleAr: String,
    val packageLine: String,
    val importLine: String
) {
    RIVERPOD(
        titleAr = "Riverpod",
        packageLine = "flutter_riverpod: ^2.6.1",
        importLine = "import 'package:flutter_riverpod/flutter_riverpod.dart';"
    ),
    BLOC(
        titleAr = "Bloc / Cubit",
        packageLine = "flutter_bloc: ^9.0.0",
        importLine = "import 'package:flutter_bloc/flutter_bloc.dart';"
    ),
    PROVIDER(
        titleAr = "Provider",
        packageLine = "provider: ^6.1.2",
        importLine = "import 'package:provider/provider.dart';"
    )
}

enum class RoutingStrategy(
    val titleAr: String,
    val packageLine: String
) {
    GO_ROUTER(
        titleAr = "GoRouter",
        packageLine = "go_router: ^14.6.3"
    ),
    NAVIGATOR_NAMED(
        titleAr = "Navigator 2.0",
        packageLine = "# Built-in Flutter Navigator"
    )
}

enum class BrandSwatch(
    val id: String,
    val nameAr: String,
    val hex: String,
    val color: Color
) {
    FLUTTER_SKY("sky", "أزرق فلتر", "0xFF0EA5E9", Color(0xFF0EA5E9)),
    EMERALD("emerald", "أخضر زمردي", "0xFF10B981", Color(0xFF10B981)),
    ROYAL_VIOLET("violet", "بنفسجي ملكي", "0xFF7C3AED", Color(0xFF7C3AED)),
    SUNSET_CORAL("coral", "برتقالي عصري", "0xFFF97316", Color(0xFFF97316)),
    CRIMSON_ROSE("rose", "وردي قرمزي", "0xFFE11D48", Color(0xFFE11D48)),
    AMBER_GOLD("amber", "ذهبي دافئ", "0xFFD97706", Color(0xFFD97706))
}

enum class TemplateModule(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val required: Boolean = false
) {
    ONBOARDING(
        id = "onboarding",
        titleAr = "شاشات الترحيب",
        titleEn = "Onboarding",
        descriptionAr = "مقدمة تفاعلية متعددة الشرائح للتعريف بالنظام"
    ),
    AUTH(
        id = "auth",
        titleAr = "المصادقة والدخول",
        titleEn = "Auth",
        descriptionAr = "تسجيل الدخول وإنشاء الحساب واستعادة كلمة المرور"
    ),
    DASHBOARD(
        id = "dashboard",
        titleAr = "لوحة التحكم",
        titleEn = "Dashboard",
        descriptionAr = "مؤشرات الأداء والإحصاءات والإجراءات السريعة",
        required = true
    ),
    CRUD_ITEMS(
        id = "items",
        titleAr = "إدارة السجلات (CRUD)",
        titleEn = "Records",
        descriptionAr = "قائمة قابلة للبحث والفلترة والإضافة والتعديل والتفاصيل",
        required = true
    ),
    NOTIFICATIONS(
        id = "notifications",
        titleAr = "مركز الإشعارات",
        titleEn = "Alerts",
        descriptionAr = "تنبيهات فورية مع تمييز المقروء وغير المقروء"
    ),
    SETTINGS(
        id = "settings",
        titleAr = "الملف الشخصي والإعدادات",
        titleEn = "Settings",
        descriptionAr = "إدارة الحساب وتبديل الثيم واللغة RTL/LTR"
    )
}

enum class SystemDomainPreset(
    val id: String,
    val titleAr: String,
    val defaultAppNameAr: String,
    val defaultAppNameEn: String,
    val defaultPackage: String,
    val entitySingularAr: String,
    val entityPluralAr: String,
    val entityDartClass: String,
    val entityDartFile: String,
    val suggestedSwatch: BrandSwatch,
    val kpiLabelsAr: List<String>,
    val kpiValues: List<String>,
    val kpiTrends: List<String>,
    val sampleRecords: List<PreviewRecord>,
    val sampleNotifications: List<PreviewNotification>
) {
    BUSINESS_GENERAL(
        id = "business",
        titleAr = "نظام أعمال عام",
        defaultAppNameAr = "نواة للأعمال",
        defaultAppNameEn = "Nawah Core",
        defaultPackage = "nawah_core_app",
        entitySingularAr = "سجل",
        entityPluralAr = "السجلات",
        entityDartClass = "SystemItem",
        entityDartFile = "system_item",
        suggestedSwatch = BrandSwatch.FLUTTER_SKY,
        kpiLabelsAr = listOf("إجمالي السجلات", "النشط اليوم", "معدل الإنجاز", "العملاء"),
        kpiValues = listOf("1,284", "48", "94%", "312"),
        kpiTrends = listOf("+12%", "+8%", "+4%", "+19%"),
        sampleRecords = listOf(
            PreviewRecord("1", "تفعيل بوابة الدفع الإلكتروني", "مالية وتشغيل", "مكتمل", "240 ر.س", "تم ربط Webhook بنجاح واختبار العمليات.", true),
            PreviewRecord("2", "مراجعة طلبات الاشتراك الجديدة", "إدارة العملاء", "قيد التنفيذ", "14 طلب", "مطلوب اعتماد 14 حساباً تجارياً جديداً.", false),
            PreviewRecord("3", "تقرير الأداء الأسبوعي للفريق", "التحليلات", "مجدول", "اليوم 4:00 م", "تصدير ملخص KPIs بصيغة PDF تلقائياً.", false),
            PreviewRecord("4", "تحديث صلاحيات المشرفين", "الأمان", "مكتمل", "6 أعضاء", "تم تطبيق سياسة الوصول الأقل امتيازاً.", true)
        ),
        sampleNotifications = listOf(
            PreviewNotification("n1", "تم اعتماد سجل جديد", "أضاف فريق التشغيل سجل التحديث الشهري للنظام", "منذ 5 دقائق", false),
            PreviewNotification("n2", "اكتمل النسخ الاحتياطي", "تم حفظ نسخة البيانات السحابية بنجاح", "منذ ساعة", false),
            PreviewNotification("n3", "مرحباً بك في القالب", "يمكنك تخصيص جميع الوحدات بسهولة من الكود", "أمس", true)
        )
    ),
    ECOMMERCE(
        id = "ecommerce",
        titleAr = "متجر إلكتروني",
        defaultAppNameAr = "متجر أفق",
        defaultAppNameEn = "Ufuq Store",
        defaultPackage = "ufuq_store_app",
        entitySingularAr = "منتج",
        entityPluralAr = "المنتجات",
        entityDartClass = "ProductItem",
        entityDartFile = "product_item",
        suggestedSwatch = BrandSwatch.ROYAL_VIOLET,
        kpiLabelsAr = listOf("مبيعات اليوم", "الطلبات الجديدة", "المنتجات المتاحة", "التقييم"),
        kpiValues = listOf("18,450 ر.س", "64", "420", "4.9 ★"),
        kpiTrends = listOf("+22%", "+15%", "+6%", "+0.2"),
        sampleRecords = listOf(
            PreviewRecord("1", "سماعات لاسلكية برو ANC", "إلكترونيات", "متوفر", "549 ر.س", "عزل ضوضاء نشط مع بطارية تدوم 36 ساعة.", true),
            PreviewRecord("2", "ساعة ذكية رياضية GPS", "أجهزة ذكية", "مخزون منخفض", "890 ر.س", "مقاومة للماء 5ATM ومراقبة نبض القلب.", false),
            PreviewRecord("3", "حقيبة ظهر عملية للابتوب", "إكسسوارات", "متوفر", "215 ر.س", "خامة مقاومة للماء مع منفذ شحن USB مدمج.", true),
            PreviewRecord("4", "لوحة مفاتيح ميكانيكية لاسلكية", "ملحقات", "قريباً", "430 ر.س", "إضاءة خلفية هادئة ومفاتيح سريعة الاستجابة.", false)
        ),
        sampleNotifications = listOf(
            PreviewNotification("n1", "طلب شراء جديد #4821", "تم تأكيد طلب بقيمة 1,120 ر.س عبر Apple Pay", "منذ دقيقتين", false),
            PreviewNotification("n2", "تنبيه انخفاض المخزون", "تبقّى 3 قطع فقط من ساعة ذكية رياضية GPS", "منذ 30 دقيقة", false),
            PreviewNotification("n3", "تم شحن 18 طلباً", "شركة التوصيل استلمت شحنات اليوم الصباحية", "اليوم", true)
        )
    ),
    CLINIC(
        id = "clinic",
        titleAr = "عيادة طبية",
        defaultAppNameAr = "عيادة شفاء",
        defaultAppNameEn = "Shifa Clinic",
        defaultPackage = "shifa_clinic_app",
        entitySingularAr = "موعد",
        entityPluralAr = "المواعيد",
        entityDartClass = "Appointment",
        entityDartFile = "appointment",
        suggestedSwatch = BrandSwatch.EMERALD,
        kpiLabelsAr = listOf("مواعيد اليوم", "المرضى الجدد", "الأطباء المناوبون", "رضا المراجعين"),
        kpiValues = listOf("38", "12", "9", "98%"),
        kpiTrends = listOf("+9%", "+3", "كامل", "+2%"),
        sampleRecords = listOf(
            PreviewRecord("1", "أحمد السالم — فحص أسنان دوري", "عيادة الأسنان", "مؤكد", "10:30 ص", "متابعة تنظيف وفحص شامل مع د. سارة.", true),
            PreviewRecord("2", "نورة العتيبي — استشارة جلدية", "الجلدية", "في الانتظار", "11:15 ص", "زيارة أولى مع ملف تحاليل مرفق.", false),
            PreviewRecord("3", "خالد المنصور — مراجعة باطنية", "الباطنية", "مؤكد", "01:00 م", "مراجعة نتائج الفحص المخبري الشهري.", true),
            PreviewRecord("4", "ليلى الحربي — جلسة علاج طبيعي", "العلاج الطبيعي", "قيد التنفيذ", "02:30 م", "الجلسة الرابعة من البرنامج التأهيلي.", false)
        ),
        sampleNotifications = listOf(
            PreviewNotification("n1", "تأكيد حضور مراجع", "قام أحمد السالم بتأكيد موعده الساعة 10:30 ص", "منذ 8 دقائق", false),
            PreviewNotification("n2", "نتائج المختبر جاهزة", "تم رفع نتائج التحاليل لملف المريض #904", "منذ 45 دقيقة", false),
            PreviewNotification("n3", "تذكير جدول الغد", "يوجد 29 موعداً مؤكداً لعيادات الغد", "أمس", true)
        )
    ),
    RESTAURANT(
        id = "restaurant",
        titleAr = "مطعم ومقهى",
        defaultAppNameAr = "مذاق POS",
        defaultAppNameEn = "Mazaq POS",
        defaultPackage = "mazaq_pos_app",
        entitySingularAr = "طلب",
        entityPluralAr = "الطلبات",
        entityDartClass = "MenuOrder",
        entityDartFile = "menu_order",
        suggestedSwatch = BrandSwatch.SUNSET_CORAL,
        kpiLabelsAr = listOf("طلبات اليوم", "إيراد الوردية", "متوسط التحضير", "الطاولات النشطة"),
        kpiValues = listOf("142", "6,820 ر.س", "11 د", "14 / 18"),
        kpiTrends = listOf("+18%", "+14%", "-2 د", "78%"),
        sampleRecords = listOf(
            PreviewRecord("1", "طلب طاولة #07 — مشويات مشكلة", "صالة الطعام", "قيد التحضير", "165 ر.س", "بدون بصل + 2 عصير ليمون بالنعناع.", false),
            PreviewRecord("2", "طلب سفري #214 — برجر ترافل", "توصيل سريع", "جاهز للاستلام", "78 ر.س", "وجبة دبل مع بطاطس مقرمشة وصوص خاص.", true),
            PreviewRecord("3", "طلب طاولة #12 — قهوة مختصة V60", "قسم المقهى", "مكتمل", "54 ر.س", "محصول إثيوبي مغسول مع تشيز كيك.", true),
            PreviewRecord("4", "طلب خارجي #219 — بيتزا مارغريتا", "تطبيق التوصيل", "قيد التحضير", "92 ر.س", "عجينة نابولي رقيقة مع ريحان طازج.", false)
        ),
        sampleNotifications = listOf(
            PreviewNotification("n1", "طلب مطبخ مستعجل #214", "مضى 12 دقيقة على الطلب وهو جاهز للتسليم", "منذ 3 دقائق", false),
            PreviewNotification("n2", "حجز طاولة عائلية", "حجز 6 أشخاص الساعة 8:30 مساءً", "منذ 25 دقيقة", false),
            PreviewNotification("n3", "إغلاق وردية الصباح", "تمت مطابقة الصندوق بنجاح دون فروقات", "اليوم", true)
        )
    ),
    TASKS(
        id = "tasks",
        titleAr = "إدارة المهام",
        defaultAppNameAr = "إنجاز للمشاريع",
        defaultAppNameEn = "Injaz Tasks",
        defaultPackage = "injaz_tasks_app",
        entitySingularAr = "مهمة",
        entityPluralAr = "المهام",
        entityDartClass = "TaskItem",
        entityDartFile = "task_item",
        suggestedSwatch = BrandSwatch.AMBER_GOLD,
        kpiLabelsAr = listOf("المهام المفتوحة", "مكتملة هذا الأسبوع", "السباق الحالي", "الالتزام"),
        kpiValues = listOf("27", "41", "Sprint 8", "91%"),
        kpiTrends = listOf("-4", "+16%", "5 أيام", "+6%"),
        sampleRecords = listOf(
            PreviewRecord("1", "تصميم نظام الهوية والألوان في Flutter", "تصميم UI", "مكتمل", "أولوية عالية", "اعتماد ColorScheme والخطوط العربية والوضع الليلي.", true),
            PreviewRecord("2", "ربط شاشة تسجيل الدخول بـ JWT API", "تطوير Dart", "قيد التنفيذ", "أولوية عالية", "حفظ التوكن بأمان وتحديث الجلسة تلقائياً.", false),
            PreviewRecord("3", "إضافة اختبارات الوحدات لـ Repository", "جودة QA", "مجدول", "أولوية متوسطة", "تغطية حالات النجاح وانقطاع الشبكة.", false),
            PreviewRecord("4", "تحضير نسخة الإطلاق لمتجر التطبيقات", "نشر", "قيد المراجعة", "أولوية عالية", "تجهيز الأيقونات ولقطات الشاشة والوصف.", false)
        ),
        sampleNotifications = listOf(
            PreviewNotification("n1", "إشارة جديدة من م. طارق", "تم اعتماد التصميم النهائي للوحة التحكم", "منذ 10 دقائق", false),
            PreviewNotification("n2", "موعد تسليم قريب", "تبقّى يومان على إغلاق Sprint 8", "منذ ساعتين", false),
            PreviewNotification("n3", "اكتمال 5 مهام", "أحسنت! حقق الفريق هدف اليوم المبكر", "أمس", true)
        )
    ),
    REAL_ESTATE(
        id = "realestate",
        titleAr = "إدارة العقارات",
        defaultAppNameAr = "ديار للعقار",
        defaultAppNameEn = "Diyar Realty",
        defaultPackage = "diyar_realty_app",
        entitySingularAr = "عقار",
        entityPluralAr = "العقارات",
        entityDartClass = "PropertyListing",
        entityDartFile = "property_listing",
        suggestedSwatch = BrandSwatch.CRIMSON_ROSE,
        kpiLabelsAr = listOf("العقارات المعروضة", "معاينات اليوم", "العقود النشطة", "نسبة الإشغال"),
        kpiValues = listOf("86", "9", "54", "93%"),
        kpiTrends = listOf("+5", "+2", "+7%", "+3%"),
        sampleRecords = listOf(
            PreviewRecord("1", "فيلا مودرن بحي الياسمين — 420م²", "للبيع", "متاح", "3,250,000 ر.س", "5 غرف نوم، مسبح خاص، نظام منزل ذكي متكامل.", true),
            PreviewRecord("2", "شقة فاخرة بإطلالة بانورامية", "للإيجار", "متاح", "75,000 ر.س/سنة", "3 غرف، موقف خاص، قريبة من محطة المترو.", true),
            PreviewRecord("3", "مكتب تجاري جاهز بطريق الملك فهد", "تجاري", "محجوز", "140,000 ر.س/سنة", "مساحة 180م² بتشطيب فاخر وغرفة اجتماعات.", false),
            PreviewRecord("4", "أرض سكنية زاوية — حي النرجس", "أراضي", "قيد التفاوض", "1,850,000 ر.س", "واجهة شمالية غربية على شارعين 20م.", false)
        ),
        sampleNotifications = listOf(
            PreviewNotification("n1", "طلب معاينة جديد", "طلب عميل معاينة فيلا حي الياسمين غداً 5:00 م", "منذ 12 دقيقة", false),
            PreviewNotification("n2", "تجديد عقد إيجار", "قارب عقد الشقة #14 على الانتهاء خلال 15 يوماً", "منذ 3 ساعات", false),
            PreviewNotification("n3", "نشر إعلان عقاري", "تم تفعيل الإعلان الجديد بنجاح على التطبيق", "أمس", true)
        )
    )
}

data class PreviewRecord(
    val id: String,
    val title: String,
    val category: String,
    val status: String,
    val metaValue: String,
    val details: String,
    val isCompleted: Boolean
)

data class PreviewNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isRead: Boolean
)

data class TemplateConfig(
    val preset: SystemDomainPreset = SystemDomainPreset.BUSINESS_GENERAL,
    val appNameAr: String = SystemDomainPreset.BUSINESS_GENERAL.defaultAppNameAr,
    val appNameEn: String = SystemDomainPreset.BUSINESS_GENERAL.defaultAppNameEn,
    val packageName: String = SystemDomainPreset.BUSINESS_GENERAL.defaultPackage,
    val apiBaseUrl: String = "https://api.example.com/v1",
    val architecture: ArchitectureStyle = ArchitectureStyle.FEATURE_FIRST,
    val stateManagement: StateManagement = StateManagement.RIVERPOD,
    val routing: RoutingStrategy = RoutingStrategy.GO_ROUTER,
    val brandSwatch: BrandSwatch = BrandSwatch.FLUTTER_SKY,
    val darkThemeDefault: Boolean = true,
    val rtlArabicDefault: Boolean = true,
    val useMaterial3: Boolean = true,
    val enabledModules: Set<TemplateModule> = TemplateModule.entries.toSet()
)

data class GeneratedFile(
    val path: String,
    val folder: String,
    val fileName: String,
    val language: String,
    val descriptionAr: String,
    val content: String
) {
    val lineCount: Int get() = content.lines().size
}
