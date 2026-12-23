package com.example.gpsmapcamera.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

data class LanguageOption(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val monogram: String? = null,
    val isIndianLanguage: Boolean = false
)

val IndianLanguageOptions = listOf(
    LanguageOption("hi", "हिन्दी", "Hindi", monogram = "ह", isIndianLanguage = true),
    LanguageOption("kn", "ಕನ್ನಡ", "Kannada", monogram = "ಕ", isIndianLanguage = true),
    LanguageOption("ta", "தமிழ்", "Tamil", monogram = "த", isIndianLanguage = true),
    LanguageOption("mr", "मराठी", "Marathi", monogram = "म", isIndianLanguage = true),
    LanguageOption("gu", "ગુજરાતી", "Gujarati", monogram = "ગ", isIndianLanguage = true),
    LanguageOption("bn", "বাংলা", "Bengali", monogram = "ব", isIndianLanguage = true),
    LanguageOption("te", "తెలుగు", "Telugu", monogram = "తె", isIndianLanguage = true),
    LanguageOption("ml", "മലയാളം", "Malayalam", monogram = "മ", isIndianLanguage = true),
    LanguageOption("pa", "ਪੰਜਾਬੀ", "Punjabi", monogram = "ਪ", isIndianLanguage = true)
)

val GlobalLanguageOptionsAfterIndian = listOf(
    LanguageOption("id", "Bahasa Indonesia", "Indonesian"),
    LanguageOption("es", "Español", "Spanish"),
    LanguageOption("vi", "Tiếng Việt", "Vietnamese"),
    LanguageOption("th", "ไทย", "Thai"),
    LanguageOption("pt", "Português", "Portuguese"),
    LanguageOption("ru", "Русский", "Russian"),
    LanguageOption("fr", "Français", "French"),
    LanguageOption("ko", "한국어", "Korean"),
    LanguageOption("de", "Deutsch", "German"),
    LanguageOption("it", "Italiano", "Italian"),
    LanguageOption("zh", "中文", "Chinese"),
    LanguageOption("ms", "Bahasa Melayu", "Malay"),
    LanguageOption("ar", "العربية", "Arabic"),
    LanguageOption("ur", "اردو", "Urdu"),
    LanguageOption("fa", "فارسی", "Persian"),
    LanguageOption("tr", "Türkçe", "Turkish"),
    LanguageOption("ja", "日本語", "Japanese")
)

val EnglishLanguageOption = LanguageOption("en", "English", "English")

val AllLanguageOptions: List<LanguageOption> =
    listOf(EnglishLanguageOption) + IndianLanguageOptions + GlobalLanguageOptionsAfterIndian

fun findLanguageOption(code: String): LanguageOption =
    AllLanguageOptions.firstOrNull { it.code == code } ?: EnglishLanguageOption

@Immutable
data class AppStrings(
    val appTitle: String = "GPS Map Camera",
    val splashSubtitle: String = "Captures proof, not just photos",
    val splashHero1: String = "Trusted.",
    val splashHero2: String = "Accurate.",
    val splashHero3: String = "Authentic.",
    val appVersionPrefix: String = "App Version",
    val chooseLanguageTitle: String = "Choose Your Preferred Language",
    val chooseLanguageSubtitle: String =
        "From the below languages, Please choose your native language, later you can change language from settings.",
    val indianLanguages: String = "Indian Languages",
    val continueInPrefix: String = "Continue in",
    val enablePermissionsTitle: String = "Enable Required Permissions",
    val enablePermissionsSubtitle: String =
        "To capture photos with GPS location stamps, we need access to your camera and location.",
    val cameraAccess: String = "Camera Access",
    val cameraAccessDesc: String = "Capture photos and videos with location information.",
    val locationAccess: String = "Location Access",
    val locationAccessDesc: String = "Add accurate GPS coordinates & address details to your photos.",
    val allowed: String = "Allowed",
    val needed: String = "Needed",
    val allowPermissions: String = "Allow Permissions",
    val openCamera: String = "Open Camera",
    val legalAgreementPrefix: String = "By continuing, you agree to our",
    val termsOfService: String = "Terms of Service",
    val legalAnd: String = "and",
    val privacyPolicy: String = "Privacy Policy",
    val modeSharePhoto: String = "SHARE PHOTO",
    val modePhoto: String = "PHOTO",
    val modeVideo: String = "VIDEO",
    val modeReports: String = "REPORTS",
    val actionPreview: String = "Preview",
    val actionAddressEdit: String = "Edit Address",
    val actionStorage: String = "Storage",
    val actionTemplate: String = "Template",
    val editAddressTitle: String = "Edit Address",
    val addManualLocationTitle: String = "Add Manual Location",
    val help: String = "Help",
    val importLocations: String = "Import Locations",
    val exportLocations: String = "Export Locations",
    val detectedAddress: String = "Detected address",
    val savedAddresses: String = "Saved addresses",
    val emptySavedAddressesPart1: String = "Tap",
    val emptySavedAddressesPart2: String =
        "to edit the detected address\nshown on your photos and save it for reuse.",
    val searchForArea: String = "Search for area",
    val titleLabel: String = "Title",
    val addressNameLabel: String = "Address name",
    val latitudeLabel: String = "Latitude",
    val longitudeLabel: String = "Longitude",
    val rangeLabel: String = "Range (in Meter)",
    val locationLabel: String = "Location",
    val line1Label: String = "Line 1",
    val line2Label: String = "Line 2",
    val line3Label: String = "Line 3",
    val unsavedChangesTitle: String = "Unsaved Changes",
    val unsavedChangesBody: String =
        "You have unsaved changes. Leaving now will discard your updates.",
    val saveAndExit: String = "Save & Exit",
    val discardChanges: String = "Discard Changes",
    val keepEditing: String = "Keep Editing",
    val templatesTitle: String = "Template",
    val templateClassic: String = "Classic",
    val templateAdvanced: String = "Advanced",
    val customizeTemplate: String = "Template Customizer",
    val myFilesTitle: String = "My Files",
    val settingsTitle: String = "Settings",
    val fileNameTitle: String = "File Name"
)

fun stringsForLanguage(code: String): AppStrings =
    UiTranslations.complete(code, baseStringsForLanguage(code))

private fun baseStringsForLanguage(code: String): AppStrings {
    return when (code) {
        "hi" -> AppStrings(
            chooseLanguageTitle = "अपनी पसंदीदा भाषा चुनें",
            chooseLanguageSubtitle = "नीचे दी गई भाषाओं में से अपनी मूल भाषा चुनें, बाद में आप सेटिंग्स से भाषा बदल सकते हैं।",
            indianLanguages = "भारतीय भाषाएँ",
            continueInPrefix = "जारी रखें:",
            enablePermissionsTitle = "आवश्यक अनुमतियाँ सक्षम करें",
            enablePermissionsSubtitle = "GPS लोकेशन स्टैम्प के साथ फ़ोटो लेने के लिए कैमरा और लोकेशन एक्सेस आवश्यक है।",
            cameraAccess = "कैमरा एक्सेस",
            locationAccess = "लोकेशन एक्सेस",
            allowed = "अनुमति दी गई",
            needed = "आवश्यक",
            allowPermissions = "अनुमति दें",
            openCamera = "कैमरा खोलें",
            editAddressTitle = "पता संपादित करें",
            detectedAddress = "पहचाना गया पता",
            savedAddresses = "सहेजे गए पते",
            settingsTitle = "सेटिंग्स",
            templatesTitle = "टेम्पलेट",
            myFilesTitle = "मेरी फ़ाइलें",
            fileNameTitle = "फ़ाइल नाम",
            unsavedChangesTitle = "असहेजे गए बदलाव",
            saveAndExit = "सहेजें और बाहर निकलें",
            discardChanges = "बदलाव हटाएँ",
            keepEditing = "संपादन जारी रखें"
        )
        "es" -> AppStrings(
            chooseLanguageTitle = "Elige tu idioma preferido",
            chooseLanguageSubtitle = "De los siguientes idiomas, elige tu idioma nativo; luego podrás cambiarlo desde los ajustes.",
            continueInPrefix = "Continuar en",
            enablePermissionsTitle = "Habilitar permisos requeridos",
            enablePermissionsSubtitle = "Para capturar fotos con sello GPS, necesitamos acceso a tu cámara y ubicación.",
            cameraAccess = "Acceso a la cámara",
            locationAccess = "Acceso a la ubicación",
            allowed = "Permitido",
            needed = "Necesario",
            allowPermissions = "Permitir permisos",
            openCamera = "Abrir cámara",
            editAddressTitle = "Editar dirección",
            detectedAddress = "Dirección detectada",
            savedAddresses = "Direcciones guardadas",
            settingsTitle = "Ajustes",
            templatesTitle = "Plantilla",
            myFilesTitle = "Mis archivos",
            fileNameTitle = "Nombre de archivo",
            unsavedChangesTitle = "Cambios sin guardar",
            saveAndExit = "Guardar y salir",
            discardChanges = "Descartar cambios",
            keepEditing = "Seguir editando"
        )
        "fr" -> AppStrings(
            chooseLanguageTitle = "Choisissez votre langue préférée",
            chooseLanguageSubtitle = "Parmi les langues ci-dessous, veuillez choisir votre langue maternelle.",
            continueInPrefix = "Continuer en",
            enablePermissionsTitle = "Activer les autorisations requises",
            cameraAccess = "Accès à la caméra",
            locationAccess = "Accès à la position",
            allowed = "Autorisé",
            needed = "Requis",
            allowPermissions = "Autoriser",
            openCamera = "Ouvrir l'appareil photo",
            editAddressTitle = "Modifier l'adresse",
            settingsTitle = "Paramètres",
            templatesTitle = "Modèles",
            myFilesTitle = "Mes fichiers",
            fileNameTitle = "Nom du fichier",
            unsavedChangesTitle = "Modifications non enregistrées",
            saveAndExit = "Enregistrer et quitter",
            discardChanges = "Ignorer",
            keepEditing = "Continuer"
        )
        "de" -> AppStrings(
            chooseLanguageTitle = "Bevorzugte Sprache wählen",
            chooseLanguageSubtitle = "Bitte wählen Sie Ihre Muttersprache aus. Sie können sie später in den Einstellungen ändern.",
            continueInPrefix = "Weiter auf",
            enablePermissionsTitle = "Erforderliche Berechtigungen",
            cameraAccess = "Kamerazugriff",
            locationAccess = "Standortzugriff",
            allowed = "Erlaubt",
            needed = "Erforderlich",
            allowPermissions = "Berechtigungen erlauben",
            openCamera = "Kamera öffnen",
            editAddressTitle = "Adresse bearbeiten",
            settingsTitle = "Einstellungen",
            templatesTitle = "Vorlage",
            myFilesTitle = "Meine Dateien",
            fileNameTitle = "Dateiname",
            unsavedChangesTitle = "Ungespeicherte Änderungen",
            saveAndExit = "Speichern & Beenden",
            discardChanges = "Verwerfen",
            keepEditing = "Weiter bearbeiten"
        )
        "pt" -> AppStrings(
            chooseLanguageTitle = "Escolha seu idioma preferido",
            continueInPrefix = "Continuar em",
            enablePermissionsTitle = "Ativar permissões necessárias",
            cameraAccess = "Acesso à câmera",
            locationAccess = "Acesso à localização",
            allowed = "Permitido",
            needed = "Necessário",
            allowPermissions = "Permitir permissões",
            openCamera = "Abrir câmera",
            editAddressTitle = "Editar endereço",
            settingsTitle = "Configurações",
            templatesTitle = "Modelo",
            myFilesTitle = "Meus arquivos",
            fileNameTitle = "Nome do arquivo"
        )
        "ru" -> AppStrings(
            chooseLanguageTitle = "Выберите предпочитаемый язык",
            continueInPrefix = "Продолжить:",
            enablePermissionsTitle = "Включите необходимые разрешения",
            cameraAccess = "Доступ к камере",
            locationAccess = "Доступ к геолокации",
            allowed = "Разрешено",
            needed = "Требуется",
            allowPermissions = "Разрешить",
            openCamera = "Открыть камеру",
            editAddressTitle = "Изменить адрес",
            settingsTitle = "Настройки",
            templatesTitle = "Шаблон",
            myFilesTitle = "Мои файлы",
            fileNameTitle = "Имя файла"
        )
        "ko" -> AppStrings(
            chooseLanguageTitle = "선호하는 언어를 선택하세요",
            continueInPrefix = "계속하기:",
            enablePermissionsTitle = "필수 권한 허용",
            cameraAccess = "카메라 접근",
            locationAccess = "위치 접근",
            allowed = "허용됨",
            needed = "필요함",
            allowPermissions = "권한 허용",
            openCamera = "카메라 열기",
            editAddressTitle = "주소 편집",
            settingsTitle = "설정",
            templatesTitle = "템플릿",
            myFilesTitle = "내 파일",
            fileNameTitle = "파일 이름"
        )
        "zh" -> AppStrings(
            chooseLanguageTitle = "选择您的首选语言",
            continueInPrefix = "继续使用",
            enablePermissionsTitle = "启用所需权限",
            cameraAccess = "相机权限",
            locationAccess = "位置权限",
            allowed = "已允许",
            needed = "需要",
            allowPermissions = "允许权限",
            openCamera = "打开相机",
            editAddressTitle = "编辑地址",
            settingsTitle = "设置",
            templatesTitle = "模板",
            myFilesTitle = "我的文件",
            fileNameTitle = "文件名"
        )
        "it" -> AppStrings(
            chooseLanguageTitle = "Scegli la lingua preferita",
            continueInPrefix = "Continua in",
            enablePermissionsTitle = "Abilita autorizzazioni richieste",
            cameraAccess = "Accesso fotocamera",
            locationAccess = "Accesso posizione",
            allowed = "Consentito",
            needed = "Necessario",
            allowPermissions = "Consenti autorizzazioni",
            openCamera = "Apri fotocamera",
            editAddressTitle = "Modifica indirizzo",
            settingsTitle = "Impostazioni",
            templatesTitle = "Modello",
            myFilesTitle = "I miei file",
            fileNameTitle = "Nome file"
        )
        "id" -> AppStrings(
            chooseLanguageTitle = "Pilih Bahasa Pilihan Anda",
            continueInPrefix = "Lanjutkan dalam",
            enablePermissionsTitle = "Aktifkan Izin yang Diperlukan",
            cameraAccess = "Akses Kamera",
            locationAccess = "Akses Lokasi",
            allowed = "Diizinkan",
            needed = "Diperlukan",
            allowPermissions = "Izinkan",
            openCamera = "Buka Kamera",
            editAddressTitle = "Edit Alamat",
            settingsTitle = "Pengaturan",
            templatesTitle = "Templat",
            myFilesTitle = "File Saya",
            fileNameTitle = "Nama File"
        )
        "ms" -> AppStrings(
            chooseLanguageTitle = "Pilih Bahasa Pilihan Anda",
            continueInPrefix = "Teruskan dalam",
            enablePermissionsTitle = "Dayakan Kebenaran Diperlukan",
            cameraAccess = "Akses Kamera",
            locationAccess = "Akses Lokasi",
            allowed = "Dibenarkan",
            needed = "Diperlukan",
            allowPermissions = "Benarkan Kebenaran",
            openCamera = "Buka Kamera",
            editAddressTitle = "Edit Alamat",
            settingsTitle = "Tetapan",
            templatesTitle = "Templat",
            myFilesTitle = "Fail Saya",
            fileNameTitle = "Nama Fail"
        )
        "vi" -> AppStrings(
            chooseLanguageTitle = "Chọn ngôn ngữ ưa thích của bạn",
            continueInPrefix = "Tiếp tục bằng",
            enablePermissionsTitle = "Bật các quyền bắt buộc",
            cameraAccess = "Quyền truy cập máy ảnh",
            locationAccess = "Quyền truy cập vị trí",
            allowed = "Đã cho phép",
            needed = "Cần thiết",
            allowPermissions = "Cho phép quyền",
            openCamera = "Mở máy ảnh",
            editAddressTitle = "Chỉnh sửa địa chỉ",
            settingsTitle = "Cài đặt",
            templatesTitle = "Mẫu",
            myFilesTitle = "Tệp của tôi",
            fileNameTitle = "Tên tệp"
        )
        "th" -> AppStrings(
            chooseLanguageTitle = "เลือกภาษาที่คุณต้องการ",
            continueInPrefix = "ดำเนินการต่อใน",
            enablePermissionsTitle = "เปิดใช้งานสิทธิ์ที่จำเป็น",
            cameraAccess = "การเข้าถึงกล้อง",
            locationAccess = "การเข้าถึงตำแหน่ง",
            allowed = "อนุญาตแล้ว",
            needed = "จำเป็น",
            allowPermissions = "อนุญาตสิทธิ์",
            openCamera = "เปิดกล้อง",
            editAddressTitle = "แก้ไขที่อยู่",
            settingsTitle = "การตั้งค่า",
            templatesTitle = "เทมเพลต",
            myFilesTitle = "ไฟล์ของฉัน",
            fileNameTitle = "ชื่อไฟล์"
        )
        "kn" -> AppStrings(
            chooseLanguageTitle = "ನಿಮ್ಮ ಆದ್ಯತೆಯ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ",
            indianLanguages = "ಭಾರತೀಯ ಭಾಷೆಗಳು",
            continueInPrefix = "ಮುಂದುವರಿಸಿ:",
            enablePermissionsTitle = "ಅಗತ್ಯವಿರುವ ಅನುಮತಿಗಳನ್ನು ಸಕ್ರಿಯಗೊಳಿಸಿ",
            allowed = "ಅನುಮತಿಸಲಾಗಿದೆ",
            needed = "ಅಗತ್ಯವಿದೆ",
            allowPermissions = "ಅನುಮತಿ ನೀಡಿ",
            openCamera = "ಕ್ಯಾಮರಾ ತೆರೆಯಿರಿ",
            settingsTitle = "ಸೆಟ್ಟಿಂಗ್‌ಗಳು"
        )
        "ta" -> AppStrings(
            chooseLanguageTitle = "உங்கள் விருப்ப மொழியைத் தேர்ந்தெடுக்கவும்",
            indianLanguages = "இந்திய மொழிகள்",
            continueInPrefix = "தொடரவும்:",
            enablePermissionsTitle = "தேவையான அனுமதிகளை இயக்கவும்",
            allowed = "அனுமதி உண்டு",
            needed = "தேவை",
            allowPermissions = "அனுமதி வழங்கவும்",
            openCamera = "கேமராவைத் திறக்கவும்",
            settingsTitle = "அமைப்புகள்"
        )
        "mr" -> AppStrings(
            chooseLanguageTitle = "तुमची पसंतीची भाषा निवडा",
            indianLanguages = "भारतीय भाषा",
            continueInPrefix = "पुढे सुरू ठेवा:",
            enablePermissionsTitle = "आवश्यक परवानग्या सक्षम करा",
            allowed = "परवानगी दिली",
            needed = "आवश्यक",
            allowPermissions = "परवानगी द्या",
            openCamera = "कॅमेरा उघडा",
            settingsTitle = "सेटिंग्ज"
        )
        "gu" -> AppStrings(
            chooseLanguageTitle = "તમારી પસંદગીની ભાષા પસંદ કરો",
            indianLanguages = "ભારતીય ભાષાઓ",
            continueInPrefix = "ચાલુ રાખો:",
            enablePermissionsTitle = "જરૂરી પરવાનગીઓ સક્ષમ કરો",
            allowed = "મંજૂર",
            needed = "જરૂરી",
            allowPermissions = "પરવાનગી આપો",
            openCamera = "કેમેરા ખોલો",
            settingsTitle = "સેટિંગ્સ"
        )
        "bn" -> AppStrings(
            chooseLanguageTitle = "আপনার পছন্দের ভাষা নির্বাচন করুন",
            indianLanguages = "ভারতীয় ভাষা",
            continueInPrefix = "চালিয়ে যান:",
            enablePermissionsTitle = "প্রয়োজনীয় অনুমতি সক্ষম করুন",
            allowed = "অনুমোদিত",
            needed = "প্রয়োজনীয়",
            allowPermissions = "অনুমতি দিন",
            openCamera = "ক্যামেরা খুলুন",
            settingsTitle = "সেটিংস"
        )
        "ar" -> AppStrings(
            chooseLanguageTitle = "اختر لغتك المفضلة",
            continueInPrefix = "المتابعة بـ",
            enablePermissionsTitle = "تفعيل الأذونات المطلوبة",
            allowed = "مسموح",
            needed = "مطلوب",
            allowPermissions = "السماح بالأذونات",
            openCamera = "فتح الكاميرا"
        )
        "ur" -> AppStrings(
            chooseLanguageTitle = "اپنی پسندیدہ زبان منتخب کریں",
            continueInPrefix = "جاری رکھیں:",
            enablePermissionsTitle = "ضروری اجازتیں فعال کریں",
            allowed = "اجازت ہے",
            needed = "ضروری",
            allowPermissions = "اجازت دیں",
            openCamera = "کیمرہ کھولیں"
        )
        "fa" -> AppStrings(
            chooseLanguageTitle = "زبان دلخواه خود را انتخاب کنید",
            continueInPrefix = "ادامه با",
            enablePermissionsTitle = "فعال کردن مجوزهای لازم",
            allowed = "مجاز",
            needed = "لازم",
            allowPermissions = "اجازه دادن مجوزها",
            openCamera = "باز کردن دوربین"
        )
        "tr" -> AppStrings(
            chooseLanguageTitle = "Tercih Ettiğiniz Dili Seçin",
            continueInPrefix = "Şununla devam et:",
            enablePermissionsTitle = "Gerekli İzinleri Etkinleştir",
            allowed = "İzin verildi",
            needed = "Gerekli",
            allowPermissions = "İzinlere İzin Ver",
            openCamera = "Kamerayı Aç"
        )
        "ja" -> AppStrings(
            chooseLanguageTitle = "希望の言語を選択してください",
            continueInPrefix = "次の言語で続行：",
            enablePermissionsTitle = "必要な権限を有効にする",
            allowed = "許可済み",
            needed = "必要",
            allowPermissions = "権限を許可",
            openCamera = "カメラを開く"
        )
        "te" -> AppStrings(
            chooseLanguageTitle = "మీకు ఇష్టమైన భాషను ఎంచుకోండి",
            continueInPrefix = "ఇందులో కొనసాగండి:",
            enablePermissionsTitle = "అవసరమైన అనుమతులను ప్రారంభించండి",
            allowed = "అనుమతించబడింది",
            needed = "అవసరం",
            allowPermissions = "అనుమతులు ఇవ్వండి",
            openCamera = "కెమెరా తెరవండి"
        )
        "ml" -> AppStrings(
            chooseLanguageTitle = "നിങ്ങളുടെ ഇഷ്ട ഭാഷ തിരഞ്ഞെടുക്കുക",
            continueInPrefix = "ഇതിൽ തുടരുക:",
            enablePermissionsTitle = "ആവശ്യമായ അനുമതികൾ ഓണാക്കുക",
            allowed = "അനുവദിച്ചു",
            needed = "ആവശ്യമാണ്",
            allowPermissions = "അനുമതികൾ നൽകുക",
            openCamera = "ക്യാമറ തുറക്കുക"
        )
        "pa" -> AppStrings(
            chooseLanguageTitle = "ਆਪਣੀ ਪਸੰਦੀਦਾ ਭਾਸ਼ਾ ਚੁਣੋ",
            continueInPrefix = "ਇਸ ਵਿੱਚ ਜਾਰੀ ਰੱਖੋ:",
            enablePermissionsTitle = "ਲੋੜੀਂਦੀਆਂ ਇਜਾਜ਼ਤਾਂ ਚਾਲੂ ਕਰੋ",
            allowed = "ਇਜਾਜ਼ਤ ਹੈ",
            needed = "ਲੋੜੀਂਦਾ",
            allowPermissions = "ਇਜਾਜ਼ਤਾਂ ਦਿਓ",
            openCamera = "ਕੈਮਰਾ ਖੋਲ੍ਹੋ"
        )
        else -> AppStrings()
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings() }

@Composable
fun appStrings(): AppStrings = LocalAppStrings.current
