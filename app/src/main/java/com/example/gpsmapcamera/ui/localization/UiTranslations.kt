package com.example.gpsmapcamera.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** Code of the language chosen in the app, e.g. "gu". */
val LocalUiLanguage = staticCompositionLocalOf { "en" }

/** The given English label in the chosen language, or unchanged when there is no translation. */
@Composable
fun tr(text: String): String = UiTranslations.translate(LocalUiLanguage.current, text)

/** The same for messages shown outside of a composable, where [LocalUiLanguage] can't be read. */
fun translateUi(language: String, text: String): String = UiTranslations.translate(language, text)

/**
 * Labels shared by several screens. Every language is one row with its entries in the order of
 * [KEYS]; UiTranslationsTest checks that no row is incomplete.
 */
object UiTranslations {

    private const val KEYS =
        "SHARE PHOTO|PHOTO|VIDEO|REPORTS|Preview|Address Edit|Storage|Template|Edit Address|Add Manual Location|" +
            "Help|Import Locations|Export Locations|Detected address|Saved addresses|Search for area|Search|Address name|Latitude|Longitude|" +
            "Range (in Meter)|Location|Camera Access|Location Access|My Files|File Name|Settings|Save|Cancel|Close|" +
            "Apply|Delete|Share|Language|App Theme|Light Mode|Dark Mode|System Default|Photo Quality|Video Quality|" +
            "High|Balanced|Compact|Stamp Orientation|Save to SD Card|Photo Report|Share Photo|Reports|How to Use|Share App|" +
            "Rate App|Privacy Policy|App Version|App Permissions|Map Type|Normal|Satellite|Short Address|Full Address|Country Flag|" +
            "Date & Time|Time Zone|Company Name|Project Name|Site Notes|Person Name|Contact Number|Compass|Altitude|Accuracy|" +
            "Stamp Settings|Font Style|Stamp Size|Stamp Position|Small|Medium|Large|Bottom|Top|Custom format|" +
            "This format is not valid|Saved address|Searching GPS…|All|Photos|Videos|Unknown location|Phone Storage|" +
            "To capture photos with GPS location stamps, we need access to your camera and location.|" +
            "Remove Ads|Use the app without ads for 10 minutes|Start 10 minutes|Ad-free time is on|Got it"

    private val ROWS = mapOf(
        "hi" to
            "फ़ोटो शेयर|फ़ोटो|वीडियो|रिपोर्ट|प्रीव्यू|पता बदलें|स्टोरेज|टेम्पलेट|पता संपादित करें|मैन्युअल लोकेशन जोड़ें|" +
            "सहायता|लोकेशन आयात करें|लोकेशन निर्यात करें|पहचाना गया पता|सहेजे गए पते|जगह खोजें|खोजें|पते का नाम|अक्षांश|देशांतर|" +
            "दायरा (मीटर में)|लोकेशन|कैमरा एक्सेस|लोकेशन एक्सेस|मेरी फ़ाइलें|फ़ाइल नाम|सेटिंग्स|सहेजें|रद्द करें|बंद करें|" +
            "लागू करें|हटाएँ|शेयर करें|भाषा|ऐप थीम|लाइट मोड|डार्क मोड|सिस्टम डिफ़ॉल्ट|फ़ोटो क्वालिटी|वीडियो क्वालिटी|" +
            "उच्च|संतुलित|छोटी|स्टैम्प की दिशा|SD कार्ड में सहेजें|फ़ोटो रिपोर्ट|फ़ोटो शेयर करें|रिपोर्ट|उपयोग कैसे करें|ऐप शेयर करें|" +
            "ऐप को रेट करें|गोपनीयता नीति|ऐप संस्करण|ऐप अनुमतियाँ|मैप का प्रकार|सामान्य|सैटेलाइट|छोटा पता|पूरा पता|देश का झंडा|" +
            "तारीख और समय|समय क्षेत्र|कंपनी का नाम|प्रोजेक्ट का नाम|साइट नोट्स|व्यक्ति का नाम|संपर्क नंबर|कम्पास|ऊँचाई|सटीकता|" +
            "स्टैम्प सेटिंग्स|फ़ॉन्ट शैली|स्टैम्प का आकार|स्टैम्प की जगह|छोटा|मध्यम|बड़ा|नीचे|ऊपर|कस्टम फ़ॉर्मेट|" +
            "यह फ़ॉर्मेट मान्य नहीं है|सहेजा गया पता|GPS खोज रहे हैं…|सभी|फ़ोटो|वीडियो|अज्ञात स्थान|फ़ोन स्टोरेज|" +
            "GPS लोकेशन स्टैम्प के साथ फ़ोटो लेने के लिए कैमरा और लोकेशन एक्सेस आवश्यक है।|" +
            "विज्ञापन हटाएँ|10 मिनट तक बिना विज्ञापन ऐप चलाएँ|10 मिनट शुरू करें|विज्ञापन-मुक्त समय चालू है|ठीक है",
        "gu" to
            "ફોટો શેર|ફોટો|વીડિયો|રિપોર્ટ|પ્રીવ્યૂ|સરનામું બદલો|સ્ટોરેજ|ટેમ્પલેટ|સરનામું સંપાદિત કરો|મેન્યુઅલ લોકેશન ઉમેરો|" +
            "મદદ|લોકેશન આયાત કરો|લોકેશન નિકાસ કરો|શોધાયેલું સરનામું|સાચવેલા સરનામા|વિસ્તાર શોધો|શોધો|સરનામાનું નામ|અક્ષાંશ|રેખાંશ|" +
            "વિસ્તાર (મીટરમાં)|લોકેશન|કેમેરા ઍક્સેસ|લોકેશન ઍક્સેસ|મારી ફાઇલો|ફાઇલનું નામ|સેટિંગ્સ|સાચવો|રદ કરો|બંધ કરો|" +
            "લાગુ કરો|કાઢી નાખો|શેર કરો|ભાષા|ઍપ થીમ|લાઇટ મોડ|ડાર્ક મોડ|સિસ્ટમ ડિફૉલ્ટ|ફોટો ક્વૉલિટી|વીડિયો ક્વૉલિટી|" +
            "ઉચ્ચ|સંતુલિત|નાની|સ્ટેમ્પની દિશા|SD કાર્ડમાં સાચવો|ફોટો રિપોર્ટ|ફોટો શેર કરો|રિપોર્ટ|કેવી રીતે વાપરવું|ઍપ શેર કરો|" +
            "ઍપને રેટ કરો|ગોપનીયતા નીતિ|ઍપ વર્ઝન|ઍપ પરવાનગીઓ|નકશાનો પ્રકાર|સામાન્ય|સેટેલાઇટ|ટૂંકું સરનામું|પૂરું સરનામું|દેશનો ધ્વજ|" +
            "તારીખ અને સમય|સમય ઝોન|કંપનીનું નામ|પ્રોજેક્ટનું નામ|સાઇટ નોંધ|વ્યક્તિનું નામ|સંપર્ક નંબર|હોકાયંત્ર|ઊંચાઈ|ચોકસાઈ|" +
            "સ્ટેમ્પ સેટિંગ્સ|ફૉન્ટ શૈલી|સ્ટેમ્પનું કદ|સ્ટેમ્પનું સ્થાન|નાનું|મધ્યમ|મોટું|નીચે|ઉપર|કસ્ટમ ફૉર્મેટ|" +
            "આ ફૉર્મેટ માન્ય નથી|સાચવેલું સરનામું|GPS શોધી રહ્યું છે…|બધા|ફોટા|વીડિયો|અજ્ઞાત સ્થાન|ફોન સ્ટોરેજ|" +
            "GPS લોકેશન સ્ટેમ્પ સાથે ફોટો લેવા માટે કેમેરા અને લોકેશનની પરવાનગી જરૂરી છે.|" +
            "જાહેરાતો દૂર કરો|10 મિનિટ સુધી જાહેરાત વગર ઍપ વાપરો|10 મિનિટ શરૂ કરો|જાહેરાત-મુક્ત સમય ચાલુ છે|બરાબર",
        "mr" to
            "फोटो शेअर|फोटो|व्हिडिओ|अहवाल|पूर्वावलोकन|पत्ता बदला|स्टोरेज|टेम्पलेट|पत्ता संपादित करा|मॅन्युअल लोकेशन जोडा|" +
            "मदत|लोकेशन आयात करा|लोकेशन निर्यात करा|आढळलेला पत्ता|जतन केलेले पत्ते|ठिकाण शोधा|शोधा|पत्त्याचे नाव|अक्षांश|रेखांश|" +
            "परिसर (मीटरमध्ये)|लोकेशन|कॅमेरा प्रवेश|लोकेशन प्रवेश|माझ्या फाइल्स|फाइलचे नाव|सेटिंग्ज|जतन करा|रद्द करा|बंद करा|" +
            "लागू करा|हटवा|शेअर करा|भाषा|अ‍ॅप थीम|लाइट मोड|डार्क मोड|सिस्टम डीफॉल्ट|फोटो गुणवत्ता|व्हिडिओ गुणवत्ता|" +
            "उच्च|संतुलित|लहान आकार|स्टॅम्पची दिशा|SD कार्डवर जतन करा|फोटो अहवाल|फोटो शेअर करा|अहवाल|कसे वापरावे|अ‍ॅप शेअर करा|" +
            "अ‍ॅपला रेट करा|गोपनीयता धोरण|अ‍ॅप आवृत्ती|अ‍ॅप परवानग्या|नकाशाचा प्रकार|सामान्य|सॅटेलाइट|लहान पत्ता|पूर्ण पत्ता|देशाचा ध्वज|" +
            "तारीख आणि वेळ|वेळ क्षेत्र|कंपनीचे नाव|प्रकल्पाचे नाव|साइट नोंदी|व्यक्तीचे नाव|संपर्क क्रमांक|होकायंत्र|उंची|अचूकता|" +
            "स्टॅम्प सेटिंग्ज|फॉन्ट शैली|स्टॅम्पचा आकार|स्टॅम्पचे स्थान|लहान|मध्यम|मोठा|खाली|वर|सानुकूल स्वरूप|" +
            "हे स्वरूप वैध नाही|जतन केलेला पत्ता|GPS शोधत आहे…|सर्व|फोटो|व्हिडिओ|अज्ञात ठिकाण|फोन स्टोरेज|" +
            "GPS लोकेशन स्टॅम्पसह फोटो काढण्यासाठी कॅमेरा आणि लोकेशनची परवानगी आवश्यक आहे.|" +
            "जाहिराती काढा|10 मिनिटे जाहिरातींशिवाय अ‍ॅप वापरा|10 मिनिटे सुरू करा|जाहिरातमुक्त वेळ सुरू आहे|ठीक आहे",
        "bn" to
            "ছবি শেয়ার|ছবি|ভিডিও|রিপোর্ট|প্রিভিউ|ঠিকানা বদলান|স্টোরেজ|টেমপ্লেট|ঠিকানা সম্পাদনা|ম্যানুয়াল অবস্থান যোগ করুন|" +
            "সহায়তা|অবস্থান আমদানি|অবস্থান রপ্তানি|শনাক্ত করা ঠিকানা|সংরক্ষিত ঠিকানা|এলাকা খুঁজুন|খুঁজুন|ঠিকানার নাম|অক্ষাংশ|দ্রাঘিমাংশ|" +
            "পরিসর (মিটারে)|অবস্থান|ক্যামেরা অ্যাক্সেস|অবস্থান অ্যাক্সেস|আমার ফাইল|ফাইলের নাম|সেটিংস|সংরক্ষণ|বাতিল|বন্ধ করুন|" +
            "প্রয়োগ করুন|মুছুন|শেয়ার|ভাষা|অ্যাপ থিম|লাইট মোড|ডার্ক মোড|সিস্টেম ডিফল্ট|ছবির মান|ভিডিওর মান|" +
            "উচ্চ|ভারসাম্যপূর্ণ|ছোট আকার|স্ট্যাম্পের দিক|SD কার্ডে সংরক্ষণ|ছবির রিপোর্ট|ছবি শেয়ার করুন|রিপোর্ট|কীভাবে ব্যবহার করবেন|অ্যাপ শেয়ার করুন|" +
            "অ্যাপকে রেট দিন|গোপনীয়তা নীতি|অ্যাপ সংস্করণ|অ্যাপের অনুমতি|মানচিত্রের ধরন|সাধারণ|স্যাটেলাইট|সংক্ষিপ্ত ঠিকানা|সম্পূর্ণ ঠিকানা|দেশের পতাকা|" +
            "তারিখ ও সময়|সময় অঞ্চল|কোম্পানির নাম|প্রকল্পের নাম|সাইট নোট|ব্যক্তির নাম|যোগাযোগ নম্বর|কম্পাস|উচ্চতা|নির্ভুলতা|" +
            "স্ট্যাম্প সেটিংস|ফন্টের ধরন|স্ট্যাম্পের আকার|স্ট্যাম্পের স্থান|ছোট|মাঝারি|বড়|নিচে|উপরে|কাস্টম ফরম্যাট|" +
            "এই ফরম্যাট সঠিক নয়|সংরক্ষিত ঠিকানা|GPS খোঁজা হচ্ছে…|সব|ছবি|ভিডিও|অজানা স্থান|ফোন স্টোরেজ|" +
            "GPS অবস্থান স্ট্যাম্পসহ ছবি তুলতে ক্যামেরা ও অবস্থানের অনুমতি প্রয়োজন।|" +
            "বিজ্ঞাপন সরান|10 মিনিট বিজ্ঞাপন ছাড়া অ্যাপ ব্যবহার করুন|10 মিনিট শুরু করুন|বিজ্ঞাপনমুক্ত সময় চালু আছে|ঠিক আছে",
        "ta" to
            "படம் பகிர்|படம்|வீடியோ|அறிக்கை|முன்னோட்டம்|முகவரி மாற்று|சேமிப்பு|டெம்ப்ளேட்|முகவரியைத் திருத்து|இடத்தை கைமுறையாகச் சேர்|" +
            "உதவி|இடங்களை இறக்குமதி செய்|இடங்களை ஏற்றுமதி செய்|கண்டறிந்த முகவரி|சேமித்த முகவரிகள்|பகுதியைத் தேடு|தேடு|முகவரி பெயர்|அட்சரேகை|தீர்க்கரேகை|" +
            "வரம்பு (மீட்டரில்)|இருப்பிடம்|கேமரா அணுகல்|இருப்பிட அணுகல்|என் கோப்புகள்|கோப்பு பெயர்|அமைப்புகள்|சேமி|ரத்து செய்|மூடு|" +
            "பயன்படுத்து|நீக்கு|பகிர்|மொழி|ஆப் தீம்|லைட் மோட்|டார்க் மோட்|சிஸ்டம் இயல்புநிலை|படத் தரம்|வீடியோ தரம்|" +
            "உயர்|சமநிலை|சிறிய அளவு|முத்திரை திசை|SD கார்டில் சேமி|பட அறிக்கை|படத்தைப் பகிர்|அறிக்கைகள்|பயன்படுத்தும் முறை|ஆப்பைப் பகிர்|" +
            "ஆப்பை மதிப்பிடு|தனியுரிமைக் கொள்கை|ஆப் பதிப்பு|ஆப் அனுமதிகள்|வரைபட வகை|சாதாரண|செயற்கைக்கோள்|சுருக்க முகவரி|முழு முகவரி|நாட்டுக் கொடி|" +
            "தேதி & நேரம்|நேர மண்டலம்|நிறுவனத்தின் பெயர்|திட்டத்தின் பெயர்|தளக் குறிப்புகள்|நபரின் பெயர்|தொடர்பு எண்|திசைகாட்டி|உயரம்|துல்லியம்|" +
            "முத்திரை அமைப்புகள்|எழுத்துரு பாணி|முத்திரை அளவு|முத்திரை இடம்|சிறியது|நடுத்தரம்|பெரியது|கீழே|மேலே|தனிப்பயன் வடிவம்|" +
            "இந்த வடிவம் செல்லாது|சேமித்த முகவரி|GPS தேடுகிறது…|அனைத்தும்|படங்கள்|வீடியோக்கள்|தெரியாத இடம்|ஃபோன் சேமிப்பு|" +
            "GPS இருப்பிட முத்திரையுடன் படம் எடுக்க கேமரா மற்றும் இருப்பிட அனுமதி தேவை.|" +
            "விளம்பரங்களை அகற்று|10 நிமிடங்கள் விளம்பரமின்றிப் பயன்படுத்துங்கள்|10 நிமிடங்களைத் தொடங்கு|விளம்பரமில்லா நேரம் இயங்குகிறது|சரி",
        "kn" to
            "ಫೋಟೋ ಹಂಚಿ|ಫೋಟೋ|ವೀಡಿಯೊ|ವರದಿ|ಮುನ್ನೋಟ|ವಿಳಾಸ ಬದಲಿಸಿ|ಸಂಗ್ರಹಣೆ|ಟೆಂಪ್ಲೇಟ್|ವಿಳಾಸ ತಿದ್ದಿ|ಸ್ಥಳವನ್ನು ಕೈಯಾರೆ ಸೇರಿಸಿ|" +
            "ಸಹಾಯ|ಸ್ಥಳಗಳನ್ನು ಆಮದು ಮಾಡಿ|ಸ್ಥಳಗಳನ್ನು ರಫ್ತು ಮಾಡಿ|ಪತ್ತೆಯಾದ ವಿಳಾಸ|ಉಳಿಸಿದ ವಿಳಾಸಗಳು|ಪ್ರದೇಶ ಹುಡುಕಿ|ಹುಡುಕಿ|ವಿಳಾಸದ ಹೆಸರು|ಅಕ್ಷಾಂಶ|ರೇಖಾಂಶ|" +
            "ವ್ಯಾಪ್ತಿ (ಮೀಟರ್‌ನಲ್ಲಿ)|ಸ್ಥಳ|ಕ್ಯಾಮರಾ ಪ್ರವೇಶ|ಸ್ಥಳ ಪ್ರವೇಶ|ನನ್ನ ಫೈಲ್‌ಗಳು|ಫೈಲ್ ಹೆಸರು|ಸೆಟ್ಟಿಂಗ್‌ಗಳು|ಉಳಿಸಿ|ರದ್ದುಮಾಡಿ|ಮುಚ್ಚಿ|" +
            "ಅನ್ವಯಿಸಿ|ಅಳಿಸಿ|ಹಂಚಿಕೊಳ್ಳಿ|ಭಾಷೆ|ಆ್ಯಪ್ ಥೀಮ್|ಲೈಟ್ ಮೋಡ್|ಡಾರ್ಕ್ ಮೋಡ್|ಸಿಸ್ಟಂ ಡೀಫಾಲ್ಟ್|ಫೋಟೋ ಗುಣಮಟ್ಟ|ವೀಡಿಯೊ ಗುಣಮಟ್ಟ|" +
            "ಉನ್ನತ|ಸಮತೋಲಿತ|ಚಿಕ್ಕ ಗಾತ್ರ|ಸ್ಟ್ಯಾಂಪ್ ದಿಕ್ಕು|SD ಕಾರ್ಡ್‌ಗೆ ಉಳಿಸಿ|ಫೋಟೋ ವರದಿ|ಫೋಟೋ ಹಂಚಿಕೊಳ್ಳಿ|ವರದಿಗಳು|ಬಳಸುವುದು ಹೇಗೆ|ಆ್ಯಪ್ ಹಂಚಿಕೊಳ್ಳಿ|" +
            "ಆ್ಯಪ್‌ಗೆ ರೇಟ್ ಮಾಡಿ|ಗೌಪ್ಯತಾ ನೀತಿ|ಆ್ಯಪ್ ಆವೃತ್ತಿ|ಆ್ಯಪ್ ಅನುಮತಿಗಳು|ನಕ್ಷೆಯ ಪ್ರಕಾರ|ಸಾಮಾನ್ಯ|ಉಪಗ್ರಹ|ಕಿರು ವಿಳಾಸ|ಪೂರ್ಣ ವಿಳಾಸ|ದೇಶದ ಧ್ವಜ|" +
            "ದಿನಾಂಕ ಮತ್ತು ಸಮಯ|ಸಮಯ ವಲಯ|ಕಂಪನಿಯ ಹೆಸರು|ಯೋಜನೆಯ ಹೆಸರು|ಸೈಟ್ ಟಿಪ್ಪಣಿಗಳು|ವ್ಯಕ್ತಿಯ ಹೆಸರು|ಸಂಪರ್ಕ ಸಂಖ್ಯೆ|ದಿಕ್ಸೂಚಿ|ಎತ್ತರ|ನಿಖರತೆ|" +
            "ಸ್ಟ್ಯಾಂಪ್ ಸೆಟ್ಟಿಂಗ್‌ಗಳು|ಅಕ್ಷರ ಶೈಲಿ|ಸ್ಟ್ಯಾಂಪ್ ಗಾತ್ರ|ಸ್ಟ್ಯಾಂಪ್ ಸ್ಥಾನ|ಚಿಕ್ಕದು|ಮಧ್ಯಮ|ದೊಡ್ಡದು|ಕೆಳಗೆ|ಮೇಲೆ|ಕಸ್ಟಮ್ ಸ್ವರೂಪ|" +
            "ಈ ಸ್ವರೂಪ ಮಾನ್ಯವಾಗಿಲ್ಲ|ಉಳಿಸಿದ ವಿಳಾಸ|GPS ಹುಡುಕುತ್ತಿದೆ…|ಎಲ್ಲಾ|ಫೋಟೋಗಳು|ವೀಡಿಯೊಗಳು|ಅಪರಿಚಿತ ಸ್ಥಳ|ಫೋನ್ ಸಂಗ್ರಹಣೆ|" +
            "GPS ಸ್ಥಳ ಸ್ಟ್ಯಾಂಪ್‌ನೊಂದಿಗೆ ಫೋಟೋ ತೆಗೆಯಲು ಕ್ಯಾಮರಾ ಮತ್ತು ಸ್ಥಳದ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ.|" +
            "ಜಾಹೀರಾತು ತೆಗೆದುಹಾಕಿ|10 ನಿಮಿಷ ಜಾಹೀರಾತಿಲ್ಲದೆ ಆ್ಯಪ್ ಬಳಸಿ|10 ನಿಮಿಷ ಪ್ರಾರಂಭಿಸಿ|ಜಾಹೀರಾತು-ಮುಕ್ತ ಸಮಯ ಚಾಲ್ತಿಯಲ್ಲಿದೆ|ಸರಿ",
        "id" to
            "BAGIKAN FOTO|FOTO|VIDEO|LAPORAN|Pratinjau|Ubah Alamat|Penyimpanan|Templat|Edit Alamat|Tambah Lokasi Manual|" +
            "Bantuan|Impor Lokasi|Ekspor Lokasi|Alamat terdeteksi|Alamat tersimpan|Cari area|Cari|Nama alamat|Lintang|Bujur|" +
            "Jangkauan (meter)|Lokasi|Akses Kamera|Akses Lokasi|File Saya|Nama File|Pengaturan|Simpan|Batal|Tutup|" +
            "Terapkan|Hapus|Bagikan|Bahasa|Tema Aplikasi|Mode Terang|Mode Gelap|Default Sistem|Kualitas Foto|Kualitas Video|" +
            "Tinggi|Seimbang|Ringkas|Orientasi Stempel|Simpan ke Kartu SD|Laporan Foto|Bagikan Foto|Laporan|Cara Penggunaan|Bagikan Aplikasi|" +
            "Beri Nilai|Kebijakan Privasi|Versi Aplikasi|Izin Aplikasi|Jenis Peta|Normal|Satelit|Alamat Singkat|Alamat Lengkap|Bendera Negara|" +
            "Tanggal & Waktu|Zona Waktu|Nama Perusahaan|Nama Proyek|Catatan Lokasi|Nama Orang|Nomor Kontak|Kompas|Ketinggian|Akurasi|" +
            "Pengaturan Stempel|Gaya Font|Ukuran Stempel|Posisi Stempel|Kecil|Sedang|Besar|Bawah|Atas|Format khusus|" +
            "Format ini tidak valid|Alamat tersimpan|Mencari GPS…|Semua|Foto|Video|Lokasi tidak diketahui|Penyimpanan Ponsel|" +
            "Untuk mengambil foto dengan stempel lokasi GPS, kami memerlukan akses ke kamera dan lokasi Anda.|" +
            "Hapus Iklan|Gunakan aplikasi tanpa iklan selama 10 menit|Mulai 10 menit|Waktu bebas iklan aktif|Mengerti",
        "ms" to
            "KONGSI FOTO|FOTO|VIDEO|LAPORAN|Pratonton|Ubah Alamat|Storan|Templat|Edit Alamat|Tambah Lokasi Manual|" +
            "Bantuan|Import Lokasi|Eksport Lokasi|Alamat dikesan|Alamat disimpan|Cari kawasan|Cari|Nama alamat|Latitud|Longitud|" +
            "Julat (meter)|Lokasi|Akses Kamera|Akses Lokasi|Fail Saya|Nama Fail|Tetapan|Simpan|Batal|Tutup|" +
            "Guna|Padam|Kongsi|Bahasa|Tema Aplikasi|Mod Cerah|Mod Gelap|Lalai Sistem|Kualiti Foto|Kualiti Video|" +
            "Tinggi|Seimbang|Padat|Orientasi Cop|Simpan ke Kad SD|Laporan Foto|Kongsi Foto|Laporan|Cara Menggunakan|Kongsi Aplikasi|" +
            "Nilaikan Aplikasi|Dasar Privasi|Versi Aplikasi|Kebenaran Aplikasi|Jenis Peta|Biasa|Satelit|Alamat Ringkas|Alamat Penuh|Bendera Negara|" +
            "Tarikh & Masa|Zon Masa|Nama Syarikat|Nama Projek|Nota Tapak|Nama Orang|Nombor Telefon|Kompas|Ketinggian|Ketepatan|" +
            "Tetapan Cop|Gaya Fon|Saiz Cop|Kedudukan Cop|Kecil|Sederhana|Besar|Bawah|Atas|Format tersuai|" +
            "Format ini tidak sah|Alamat disimpan|Mencari GPS…|Semua|Foto|Video|Lokasi tidak diketahui|Storan Telefon|" +
            "Untuk mengambil foto dengan cop lokasi GPS, kami memerlukan akses kepada kamera dan lokasi anda.|" +
            "Buang Iklan|Guna aplikasi tanpa iklan selama 10 minit|Mula 10 minit|Masa tanpa iklan sedang aktif|Faham",
        "es" to
            "COMPARTIR|FOTO|VIDEO|INFORMES|Vista previa|Cambiar dirección|Archivos|Plantilla|Editar dirección|Añadir ubicación manual|" +
            "Ayuda|Importar ubicaciones|Exportar ubicaciones|Dirección detectada|Direcciones guardadas|Buscar zona|Buscar|Nombre de la dirección|Latitud|Longitud|" +
            "Radio (en metros)|Ubicación|Acceso a la cámara|Acceso a la ubicación|Mis archivos|Nombre de archivo|Ajustes|Guardar|Cancelar|Cerrar|" +
            "Aplicar|Eliminar|Compartir|Idioma|Tema de la app|Modo claro|Modo oscuro|Predeterminado del sistema|Calidad de foto|Calidad de video|" +
            "Alta|Equilibrada|Compacta|Orientación del sello|Guardar en tarjeta SD|Informe de fotos|Compartir foto|Informes|Cómo usar|Compartir app|" +
            "Valorar app|Política de privacidad|Versión de la app|Permisos de la app|Tipo de mapa|Normal|Satélite|Dirección corta|Dirección completa|Bandera del país|" +
            "Fecha y hora|Zona horaria|Nombre de la empresa|Nombre del proyecto|Notas de obra|Nombre de la persona|Número de contacto|Brújula|Altitud|Precisión|" +
            "Ajustes del sello|Estilo de fuente|Tamaño del sello|Posición del sello|Pequeño|Mediano|Grande|Abajo|Arriba|Formato personalizado|" +
            "Este formato no es válido|Dirección guardada|Buscando GPS…|Todo|Fotos|Videos|Ubicación desconocida|Almacenamiento del teléfono|" +
            "Para capturar fotos con sello GPS, necesitamos acceso a tu cámara y ubicación.|" +
            "Quitar anuncios|Usa la app sin anuncios durante 10 minutos|Iniciar 10 minutos|Tiempo sin anuncios activo|Entendido",
        "pt" to
            "PARTILHAR|FOTO|VÍDEO|RELATÓRIOS|Prévia|Mudar endereço|Arquivos|Modelo|Editar endereço|Adicionar local manual|" +
            "Ajuda|Importar locais|Exportar locais|Endereço detectado|Endereços salvos|Buscar área|Buscar|Nome do endereço|Latitude|Longitude|" +
            "Raio (em metros)|Localização|Acesso à câmera|Acesso à localização|Meus arquivos|Nome do arquivo|Configurações|Salvar|Cancelar|Fechar|" +
            "Aplicar|Excluir|Compartilhar|Idioma|Tema do app|Modo claro|Modo escuro|Padrão do sistema|Qualidade da foto|Qualidade do vídeo|" +
            "Alta|Equilibrada|Compacta|Orientação do carimbo|Salvar no cartão SD|Relatório de fotos|Compartilhar foto|Relatórios|Como usar|Compartilhar app|" +
            "Avaliar app|Política de privacidade|Versão do app|Permissões do app|Tipo de mapa|Normal|Satélite|Endereço curto|Endereço completo|Bandeira do país|" +
            "Data e hora|Fuso horário|Nome da empresa|Nome do projeto|Notas da obra|Nome da pessoa|Número de contato|Bússola|Altitude|Precisão|" +
            "Configurações do carimbo|Estilo da fonte|Tamanho do carimbo|Posição do carimbo|Pequeno|Médio|Grande|Embaixo|Em cima|Formato personalizado|" +
            "Este formato não é válido|Endereço salvo|Procurando GPS…|Tudo|Fotos|Vídeos|Local desconhecido|Armazenamento do telefone|" +
            "Para tirar fotos com carimbo de localização GPS, precisamos de acesso à câmera e à localização.|" +
            "Remover anúncios|Use o app sem anúncios por 10 minutos|Iniciar 10 minutos|Tempo sem anúncios ativo|Entendi",
        "fr" to
            "PARTAGER|PHOTO|VIDÉO|RAPPORTS|Aperçu|Changer l'adresse|Fichiers|Modèle|Modifier l'adresse|Ajouter un lieu manuel|" +
            "Aide|Importer des lieux|Exporter des lieux|Adresse détectée|Adresses enregistrées|Rechercher une zone|Rechercher|Nom de l'adresse|Latitude|Longitude|" +
            "Rayon (en mètres)|Position|Accès à la caméra|Accès à la position|Mes fichiers|Nom du fichier|Paramètres|Enregistrer|Annuler|Fermer|" +
            "Appliquer|Supprimer|Partager|Langue|Thème|Mode clair|Mode sombre|Réglage du système|Qualité photo|Qualité vidéo|" +
            "Haute|Équilibrée|Compacte|Orientation du tampon|Enregistrer sur carte SD|Rapport photo|Partager la photo|Rapports|Mode d'emploi|Partager l'appli|" +
            "Noter l'appli|Politique de confidentialité|Version de l'appli|Autorisations|Type de carte|Normal|Satellite|Adresse courte|Adresse complète|Drapeau du pays|" +
            "Date et heure|Fuseau horaire|Nom de l'entreprise|Nom du projet|Notes de chantier|Nom de la personne|Numéro de contact|Boussole|Altitude|Précision|" +
            "Réglages du tampon|Police|Taille du tampon|Position du tampon|Petit|Moyen|Grand|En bas|En haut|Format personnalisé|" +
            "Ce format n'est pas valide|Adresse enregistrée|Recherche GPS…|Tout|Photos|Vidéos|Lieu inconnu|Stockage du téléphone|" +
            "Pour prendre des photos avec un tampon GPS, nous avons besoin d'accéder à la caméra et à la position.|" +
            "Supprimer les pubs|Utilisez l'appli sans pub pendant 10 minutes|Démarrer 10 minutes|Le temps sans pub est actif|Compris",
        "de" to
            "FOTO TEILEN|FOTO|VIDEO|BERICHTE|Vorschau|Adresse ändern|Speicher|Vorlage|Adresse bearbeiten|Standort manuell hinzufügen|" +
            "Hilfe|Standorte importieren|Standorte exportieren|Erkannte Adresse|Gespeicherte Adressen|Gebiet suchen|Suchen|Adressname|Breitengrad|Längengrad|" +
            "Radius (in Metern)|Standort|Kamerazugriff|Standortzugriff|Meine Dateien|Dateiname|Einstellungen|Speichern|Abbrechen|Schließen|" +
            "Übernehmen|Löschen|Teilen|Sprache|App-Design|Heller Modus|Dunkler Modus|Systemstandard|Fotoqualität|Videoqualität|" +
            "Hoch|Ausgewogen|Kompakt|Ausrichtung|Auf SD-Karte speichern|Fotobericht|Foto teilen|Berichte|Anleitung|App teilen|" +
            "App bewerten|Datenschutz|App-Version|App-Berechtigungen|Kartentyp|Normal|Satellit|Kurze Adresse|Vollständige Adresse|Landesflagge|" +
            "Datum und Uhrzeit|Zeitzone|Firmenname|Projektname|Baustellennotizen|Name der Person|Kontaktnummer|Kompass|Höhe|Genauigkeit|" +
            "Stempeleinstellungen|Schriftart|Stempelgröße|Stempelposition|Klein|Mittel|Groß|Unten|Oben|Eigenes Format|" +
            "Dieses Format ist ungültig|Gespeicherte Adresse|GPS wird gesucht…|Alle|Fotos|Videos|Unbekannter Ort|Telefonspeicher|" +
            "Für Fotos mit GPS-Stempel benötigen wir Zugriff auf Kamera und Standort.|" +
            "Werbung entfernen|App 10 Minuten lang ohne Werbung nutzen|10 Minuten starten|Werbefreie Zeit läuft|Verstanden",
        "it" to
            "CONDIVIDI|FOTO|VIDEO|REPORT|Anteprima|Cambia indirizzo|Archivio|Modello|Modifica indirizzo|Aggiungi posizione manuale|" +
            "Aiuto|Importa posizioni|Esporta posizioni|Indirizzo rilevato|Indirizzi salvati|Cerca zona|Cerca|Nome indirizzo|Latitudine|Longitudine|" +
            "Raggio (in metri)|Posizione|Accesso fotocamera|Accesso posizione|I miei file|Nome file|Impostazioni|Salva|Annulla|Chiudi|" +
            "Applica|Elimina|Condividi|Lingua|Tema app|Modalità chiara|Modalità scura|Predefinito di sistema|Qualità foto|Qualità video|" +
            "Alta|Bilanciata|Compatta|Orientamento timbro|Salva su scheda SD|Report foto|Condividi foto|Report|Come si usa|Condividi app|" +
            "Valuta app|Informativa sulla privacy|Versione app|Autorizzazioni app|Tipo di mappa|Normale|Satellite|Indirizzo breve|Indirizzo completo|Bandiera del paese|" +
            "Data e ora|Fuso orario|Nome azienda|Nome progetto|Note di cantiere|Nome persona|Numero di contatto|Bussola|Altitudine|Precisione|" +
            "Impostazioni timbro|Stile carattere|Dimensione timbro|Posizione timbro|Piccolo|Medio|Grande|In basso|In alto|Formato personalizzato|" +
            "Questo formato non è valido|Indirizzo salvato|Ricerca GPS…|Tutto|Foto|Video|Posizione sconosciuta|Memoria del telefono|" +
            "Per scattare foto con il timbro GPS, abbiamo bisogno di accedere a fotocamera e posizione.|" +
            "Rimuovi annunci|Usa l'app senza annunci per 10 minuti|Avvia 10 minuti|Il tempo senza annunci è attivo|Ho capito",
        "ru" to
            "ПОДЕЛИТЬСЯ|ФОТО|ВИДЕО|ОТЧЁТЫ|Просмотр|Сменить адрес|Файлы|Шаблон|Изменить адрес|Добавить место вручную|" +
            "Помощь|Импорт мест|Экспорт мест|Определённый адрес|Сохранённые адреса|Поиск района|Найти|Название адреса|Широта|Долгота|" +
            "Радиус (в метрах)|Местоположение|Доступ к камере|Доступ к геолокации|Мои файлы|Имя файла|Настройки|Сохранить|Отмена|Закрыть|" +
            "Применить|Удалить|Поделиться|Язык|Тема|Светлая|Тёмная|Как в системе|Качество фото|Качество видео|" +
            "Высокое|Среднее|Компактное|Ориентация штампа|Сохранять на SD-карту|Фотоотчёт|Поделиться фото|Отчёты|Как пользоваться|Поделиться приложением|" +
            "Оценить приложение|Политика конфиденциальности|Версия приложения|Разрешения|Тип карты|Обычная|Спутник|Краткий адрес|Полный адрес|Флаг страны|" +
            "Дата и время|Часовой пояс|Название компании|Название проекта|Заметки по объекту|Имя человека|Контактный номер|Компас|Высота|Точность|" +
            "Настройки штампа|Шрифт|Размер штампа|Положение штампа|Маленький|Средний|Большой|Снизу|Сверху|Свой формат|" +
            "Неверный формат|Сохранённый адрес|Поиск GPS…|Все|Фото|Видео|Неизвестное место|Память телефона|" +
            "Чтобы делать фото с GPS-штампом, нужен доступ к камере и геолокации.|" +
            "Убрать рекламу|Пользуйтесь приложением без рекламы 10 минут|Начать 10 минут|Время без рекламы идёт|Понятно",
        "vi" to
            "CHIA SẺ ẢNH|ẢNH|VIDEO|BÁO CÁO|Xem trước|Đổi địa chỉ|Lưu trữ|Mẫu|Chỉnh sửa địa chỉ|Thêm vị trí thủ công|" +
            "Trợ giúp|Nhập vị trí|Xuất vị trí|Địa chỉ phát hiện|Địa chỉ đã lưu|Tìm khu vực|Tìm|Tên địa chỉ|Vĩ độ|Kinh độ|" +
            "Phạm vi (mét)|Vị trí|Quyền truy cập máy ảnh|Quyền truy cập vị trí|Tệp của tôi|Tên tệp|Cài đặt|Lưu|Hủy|Đóng|" +
            "Áp dụng|Xóa|Chia sẻ|Ngôn ngữ|Giao diện|Chế độ sáng|Chế độ tối|Mặc định hệ thống|Chất lượng ảnh|Chất lượng video|" +
            "Cao|Cân bằng|Nhỏ gọn|Hướng dấu|Lưu vào thẻ SD|Báo cáo ảnh|Chia sẻ ảnh|Báo cáo|Cách sử dụng|Chia sẻ ứng dụng|" +
            "Đánh giá ứng dụng|Chính sách quyền riêng tư|Phiên bản|Quyền ứng dụng|Loại bản đồ|Thường|Vệ tinh|Địa chỉ ngắn|Địa chỉ đầy đủ|Cờ quốc gia|" +
            "Ngày & giờ|Múi giờ|Tên công ty|Tên dự án|Ghi chú công trường|Tên người|Số liên hệ|La bàn|Độ cao|Độ chính xác|" +
            "Cài đặt dấu|Kiểu chữ|Cỡ dấu|Vị trí dấu|Nhỏ|Vừa|Lớn|Dưới|Trên|Định dạng tùy chỉnh|" +
            "Định dạng này không hợp lệ|Địa chỉ đã lưu|Đang tìm GPS…|Tất cả|Ảnh|Video|Vị trí không xác định|Bộ nhớ điện thoại|" +
            "Để chụp ảnh có dấu vị trí GPS, chúng tôi cần quyền truy cập máy ảnh và vị trí của bạn.|" +
            "Xóa quảng cáo|Dùng ứng dụng không quảng cáo trong 10 phút|Bắt đầu 10 phút|Đang trong thời gian không quảng cáo|Đã hiểu",
        "th" to
            "แชร์รูป|รูปภาพ|วิดีโอ|รายงาน|ดูตัวอย่าง|เปลี่ยนที่อยู่|ที่เก็บข้อมูล|เทมเพลต|แก้ไขที่อยู่|เพิ่มตำแหน่งเอง|" +
            "ช่วยเหลือ|นำเข้าตำแหน่ง|ส่งออกตำแหน่ง|ที่อยู่ที่ตรวจพบ|ที่อยู่ที่บันทึกไว้|ค้นหาพื้นที่|ค้นหา|ชื่อที่อยู่|ละติจูด|ลองจิจูด|" +
            "ระยะ (เมตร)|ตำแหน่ง|การเข้าถึงกล้อง|การเข้าถึงตำแหน่ง|ไฟล์ของฉัน|ชื่อไฟล์|การตั้งค่า|บันทึก|ยกเลิก|ปิด|" +
            "ใช้|ลบ|แชร์|ภาษา|ธีมแอป|โหมดสว่าง|โหมดมืด|ค่าเริ่มต้นของระบบ|คุณภาพรูปภาพ|คุณภาพวิดีโอ|" +
            "สูง|สมดุล|กะทัดรัด|การวางแนวตราประทับ|บันทึกลงการ์ด SD|รายงานรูปภาพ|แชร์รูปภาพ|รายงาน|วิธีใช้|แชร์แอป|" +
            "ให้คะแนนแอป|นโยบายความเป็นส่วนตัว|เวอร์ชันแอป|สิทธิ์ของแอป|ประเภทแผนที่|ปกติ|ดาวเทียม|ที่อยู่แบบสั้น|ที่อยู่เต็ม|ธงประเทศ|" +
            "วันที่และเวลา|เขตเวลา|ชื่อบริษัท|ชื่อโครงการ|บันทึกหน้างาน|ชื่อบุคคล|หมายเลขติดต่อ|เข็มทิศ|ความสูง|ความแม่นยำ|" +
            "การตั้งค่าตราประทับ|รูปแบบอักษร|ขนาดตราประทับ|ตำแหน่งตราประทับ|เล็ก|กลาง|ใหญ่|ล่าง|บน|รูปแบบกำหนดเอง|" +
            "รูปแบบนี้ไม่ถูกต้อง|ที่อยู่ที่บันทึกไว้|กำลังค้นหา GPS…|ทั้งหมด|รูปภาพ|วิดีโอ|ไม่ทราบตำแหน่ง|ที่เก็บข้อมูลโทรศัพท์|" +
            "ในการถ่ายรูปพร้อมตราประทับตำแหน่ง GPS เราต้องเข้าถึงกล้องและตำแหน่งของคุณ|" +
            "ลบโฆษณา|ใช้แอปแบบไม่มีโฆษณา 10 นาที|เริ่ม 10 นาที|เปิดช่วงเวลาไม่มีโฆษณาอยู่|เข้าใจแล้ว",
        "ko" to
            "사진 공유|사진|동영상|보고서|미리보기|주소 변경|저장소|템플릿|주소 편집|위치 직접 추가|" +
            "도움말|위치 가져오기|위치 내보내기|감지된 주소|저장된 주소|지역 검색|검색|주소 이름|위도|경도|" +
            "범위(미터)|위치|카메라 접근|위치 접근|내 파일|파일 이름|설정|저장|취소|닫기|" +
            "적용|삭제|공유|언어|앱 테마|라이트 모드|다크 모드|시스템 기본값|사진 품질|동영상 품질|" +
            "높음|균형|작게|스탬프 방향|SD 카드에 저장|사진 보고서|사진 공유|보고서|사용 방법|앱 공유|" +
            "앱 평가|개인정보 처리방침|앱 버전|앱 권한|지도 유형|일반|위성|짧은 주소|전체 주소|국기|" +
            "날짜 및 시간|시간대|회사 이름|프로젝트 이름|현장 메모|담당자 이름|연락처|나침반|고도|정확도|" +
            "스탬프 설정|글꼴|스탬프 크기|스탬프 위치|작게|보통|크게|아래|위|사용자 지정 형식|" +
            "올바르지 않은 형식입니다|저장된 주소|GPS 검색 중…|전체|사진|동영상|알 수 없는 위치|휴대전화 저장소|" +
            "GPS 위치 스탬프가 있는 사진을 찍으려면 카메라와 위치 권한이 필요합니다.|" +
            "광고 제거|10분 동안 광고 없이 앱 사용|10분 시작|광고 없는 시간이 진행 중입니다|확인",
        "zh" to
            "分享照片|照片|视频|报告|预览|更改地址|存储|模板|编辑地址|手动添加位置|" +
            "帮助|导入位置|导出位置|检测到的地址|已保存的地址|搜索区域|搜索|地址名称|纬度|经度|" +
            "范围（米）|位置|相机权限|位置权限|我的文件|文件名|设置|保存|取消|关闭|" +
            "应用|删除|分享|语言|应用主题|浅色模式|深色模式|跟随系统|照片质量|视频质量|" +
            "高|均衡|紧凑|水印方向|保存到SD卡|照片报告|分享照片|报告|使用方法|分享应用|" +
            "评价应用|隐私政策|应用版本|应用权限|地图类型|普通|卫星|简短地址|完整地址|国旗|" +
            "日期和时间|时区|公司名称|项目名称|现场备注|人员姓名|联系电话|指南针|海拔|精度|" +
            "水印设置|字体样式|水印大小|水印位置|小|中|大|底部|顶部|自定义格式|" +
            "此格式无效|已保存的地址|正在搜索GPS…|全部|照片|视频|未知位置|手机存储|" +
            "要拍摄带GPS位置水印的照片，需要访问您的相机和位置。|" +
            "移除广告|10分钟内无广告使用应用|开始10分钟|无广告时间进行中|知道了",
        "ar" to
            "مشاركة صورة|صورة|فيديو|تقارير|معاينة|تعديل العنوان|التخزين|القالب|تعديل العنوان|إضافة موقع يدوي|مساعدة|استيراد المواقع|" +
            "تصدير المواقع|العنوان المكتشف|العناوين المحفوظة|ابحث عن منطقة|بحث|اسم العنوان|خط العرض|خط الطول|النطاق (بالمتر)|الموقع|الوصول إلى الكاميرا|الوصول إلى الموقع|" +
            "ملفاتي|اسم الملف|الإعدادات|حفظ|إلغاء|إغلاق|تطبيق|حذف|مشاركة|اللغة|مظهر التطبيق|الوضع الفاتح|" +
            "الوضع الداكن|إعداد النظام|جودة الصورة|جودة الفيديو|عالية|متوازنة|مضغوطة|اتجاه الختم|الحفظ على بطاقة SD|تقرير الصور|مشاركة الصورة|التقارير|" +
            "طريقة الاستخدام|مشاركة التطبيق|قيّم التطبيق|سياسة الخصوصية|إصدار التطبيق|أذونات التطبيق|نوع الخريطة|عادية|قمر صناعي|عنوان مختصر|العنوان الكامل|علم الدولة|" +
            "التاريخ والوقت|المنطقة الزمنية|اسم الشركة|اسم المشروع|ملاحظات الموقع|اسم الشخص|رقم الاتصال|البوصلة|الارتفاع|الدقة|إعدادات الختم|نمط الخط|" +
            "حجم الختم|موضع الختم|صغير|متوسط|كبير|أسفل|أعلى|تنسيق مخصص|هذا التنسيق غير صالح|عنوان محفوظ|جارٍ البحث عن GPS…|الكل|" +
            "الصور|الفيديوهات|موقع غير معروف|تخزين الهاتف|لالتقاط صور مع ختم موقع GPS، نحتاج إلى الوصول إلى الكاميرا والموقع.|إزالة الإعلانات|استخدم التطبيق بدون إعلانات لمدة 10 دقائق|ابدأ 10 دقائق|وقت بدون إعلانات مفعّل|حسنًا",
        "ur" to
            "تصویر شیئر کریں|تصویر|ویڈیو|رپورٹس|پیش منظر|پتہ ترمیم|اسٹوریج|ٹیمپلیٹ|پتہ ترمیم کریں|دستی مقام شامل کریں|مدد|مقامات درآمد کریں|" +
            "مقامات برآمد کریں|معلوم شدہ پتہ|محفوظ پتے|علاقہ تلاش کریں|تلاش|پتے کا نام|عرض البلد|طول البلد|دائرہ (میٹر میں)|مقام|کیمرہ رسائی|مقام رسائی|" +
            "میری فائلیں|فائل کا نام|ترتیبات|محفوظ کریں|منسوخ کریں|بند کریں|لاگو کریں|حذف کریں|شیئر کریں|زبان|ایپ تھیم|لائٹ موڈ|" +
            "ڈارک موڈ|سسٹم ڈیفالٹ|تصویر کا معیار|ویڈیو کا معیار|اعلیٰ|متوازن|کمپیکٹ|اسٹیمپ کی سمت|SD کارڈ میں محفوظ کریں|تصویری رپورٹ|تصویر شیئر کریں|رپورٹس|" +
            "استعمال کا طریقہ|ایپ شیئر کریں|ایپ کو ریٹ کریں|رازداری کی پالیسی|ایپ ورژن|ایپ کی اجازتیں|نقشے کی قسم|عام|سیٹلائٹ|مختصر پتہ|مکمل پتہ|ملک کا جھنڈا|" +
            "تاریخ اور وقت|ٹائم زون|کمپنی کا نام|پروجیکٹ کا نام|سائٹ نوٹس|شخص کا نام|رابطہ نمبر|قطب نما|بلندی|درستگی|اسٹیمپ ترتیبات|فونٹ کا انداز|" +
            "اسٹیمپ کا سائز|اسٹیمپ کی جگہ|چھوٹا|درمیانہ|بڑا|نیچے|اوپر|حسب ضرورت فارمیٹ|یہ فارمیٹ درست نہیں ہے|محفوظ پتہ|GPS تلاش ہو رہا ہے…|سب|" +
            "تصاویر|ویڈیوز|نامعلوم مقام|فون اسٹوریج|GPS مقام اسٹیمپ کے ساتھ تصاویر لینے کے لیے ہمیں آپ کے کیمرے اور مقام تک رسائی درکار ہے۔|اشتہارات ہٹائیں|10 منٹ تک بغیر اشتہارات ایپ استعمال کریں|10 منٹ شروع کریں|بغیر اشتہار وقت جاری ہے|ٹھیک ہے",
        "fa" to
            "اشتراک عکس|عکس|ویدیو|گزارش‌ها|پیش‌نمایش|ویرایش آدرس|ذخیره‌سازی|قالب|ویرایش آدرس|افزودن مکان دستی|راهنما|وارد کردن مکان‌ها|" +
            "صادر کردن مکان‌ها|آدرس شناسایی‌شده|آدرس‌های ذخیره‌شده|جستجوی منطقه|جستجو|نام آدرس|عرض جغرافیایی|طول جغرافیایی|محدوده (به متر)|مکان|دسترسی به دوربین|دسترسی به مکان|" +
            "فایل‌های من|نام فایل|تنظیمات|ذخیره|لغو|بستن|اعمال|حذف|اشتراک‌گذاری|زبان|پوسته برنامه|حالت روشن|" +
            "حالت تاریک|پیش‌فرض سیستم|کیفیت عکس|کیفیت ویدیو|بالا|متعادل|فشرده|جهت مهر|ذخیره در کارت SD|گزارش عکس|اشتراک عکس|گزارش‌ها|" +
            "نحوه استفاده|اشتراک برنامه|امتیاز به برنامه|سیاست حریم خصوصی|نسخه برنامه|مجوزهای برنامه|نوع نقشه|عادی|ماهواره‌ای|آدرس کوتاه|آدرس کامل|پرچم کشور|" +
            "تاریخ و زمان|منطقه زمانی|نام شرکت|نام پروژه|یادداشت‌های محل|نام شخص|شماره تماس|قطب‌نما|ارتفاع|دقت|تنظیمات مهر|سبک قلم|" +
            "اندازه مهر|موقعیت مهر|کوچک|متوسط|بزرگ|پایین|بالا|قالب سفارشی|این قالب معتبر نیست|آدرس ذخیره‌شده|در حال جستجوی GPS…|همه|" +
            "عکس‌ها|ویدیوها|مکان نامشخص|حافظه گوشی|برای گرفتن عکس با مهر مکان GPS، به دوربین و مکان شما دسترسی نیاز داریم.|حذف تبلیغات|۱۰ دقیقه بدون تبلیغات از برنامه استفاده کنید|شروع ۱۰ دقیقه|زمان بدون تبلیغات فعال است|متوجه شدم",
        "tr" to
            "FOTOĞRAF PAYLAŞ|FOTOĞRAF|VİDEO|RAPORLAR|Önizleme|Adres Düzenle|Depolama|Şablon|Adresi Düzenle|Manuel Konum Ekle|Yardım|Konumları İçe Aktar|" +
            "Konumları Dışa Aktar|Algılanan adres|Kayıtlı adresler|Bölge ara|Ara|Adres adı|Enlem|Boylam|Menzil (metre)|Konum|Kamera Erişimi|Konum Erişimi|" +
            "Dosyalarım|Dosya Adı|Ayarlar|Kaydet|İptal|Kapat|Uygula|Sil|Paylaş|Dil|Uygulama Teması|Açık Mod|" +
            "Koyu Mod|Sistem Varsayılanı|Fotoğraf Kalitesi|Video Kalitesi|Yüksek|Dengeli|Kompakt|Damga Yönü|SD Karta Kaydet|Fotoğraf Raporu|Fotoğraf Paylaş|Raporlar|" +
            "Nasıl Kullanılır|Uygulamayı Paylaş|Uygulamayı Değerlendir|Gizlilik Politikası|Uygulama Sürümü|Uygulama İzinleri|Harita Türü|Normal|Uydu|Kısa Adres|Tam Adres|Ülke Bayrağı|" +
            "Tarih ve Saat|Saat Dilimi|Şirket Adı|Proje Adı|Saha Notları|Kişi Adı|İletişim Numarası|Pusula|Rakım|Doğruluk|Damga Ayarları|Yazı Tipi Stili|" +
            "Damga Boyutu|Damga Konumu|Küçük|Orta|Büyük|Alt|Üst|Özel biçim|Bu biçim geçerli değil|Kayıtlı adres|GPS aranıyor…|Tümü|" +
            "Fotoğraflar|Videolar|Bilinmeyen konum|Telefon Depolaması|GPS konum damgalı fotoğraf çekmek için kameranıza ve konumunuza erişmemiz gerekiyor.|Reklamları Kaldır|Uygulamayı 10 dakika reklamsız kullanın|10 dakikayı başlat|Reklamsız süre açık|Anladım",
        "ja" to
            "写真を共有|写真|動画|レポート|プレビュー|住所編集|保存先|テンプレート|住所を編集|手動で場所を追加|ヘルプ|場所をインポート|" +
            "場所をエクスポート|検出された住所|保存した住所|エリアを検索|検索|住所名|緯度|経度|範囲（メートル）|場所|カメラへのアクセス|位置情報へのアクセス|" +
            "マイファイル|ファイル名|設定|保存|キャンセル|閉じる|適用|削除|共有|言語|アプリのテーマ|ライトモード|" +
            "ダークモード|システムのデフォルト|写真の画質|動画の画質|高|バランス|コンパクト|スタンプの向き|SDカードに保存|写真レポート|写真を共有|レポート|" +
            "使い方|アプリを共有|アプリを評価|プライバシーポリシー|アプリのバージョン|アプリの権限|地図の種類|標準|航空写真|短い住所|完全な住所|国旗|" +
            "日付と時刻|タイムゾーン|会社名|プロジェクト名|現場メモ|氏名|連絡先番号|コンパス|高度|精度|スタンプ設定|フォントスタイル|" +
            "スタンプのサイズ|スタンプの位置|小|中|大|下|上|カスタム形式|この形式は無効です|保存した住所|GPSを検索中…|すべて|" +
            "写真|動画|不明な場所|本体ストレージ|GPS位置スタンプ付きの写真を撮影するには、カメラと位置情報へのアクセスが必要です。|広告を削除|10分間広告なしでアプリを使用|10分間を開始|広告なしの時間が有効です|OK",
        "te" to
            "ఫోటో షేర్|ఫోటో|వీడియో|రిపోర్ట్‌లు|ప్రివ్యూ|చిరునామా మార్చు|స్టోరేజ్|టెంప్లేట్|చిరునామా మార్చండి|మాన్యువల్ లొకేషన్ జోడించండి|సహాయం|లొకేషన్‌లు దిగుమతి చేయండి|" +
            "లొకేషన్‌లు ఎగుమతి చేయండి|గుర్తించిన చిరునామా|సేవ్ చేసిన చిరునామాలు|ప్రాంతం కోసం వెతకండి|వెతకండి|చిరునామా పేరు|అక్షాంశం|రేఖాంశం|పరిధి (మీటర్లలో)|లొకేషన్|కెమెరా యాక్సెస్|లొకేషన్ యాక్సెస్|" +
            "నా ఫైల్‌లు|ఫైల్ పేరు|సెట్టింగ్‌లు|సేవ్ చేయండి|రద్దు చేయండి|మూసివేయండి|వర్తింపజేయండి|తొలగించండి|షేర్ చేయండి|భాష|యాప్ థీమ్|లైట్ మోడ్|" +
            "డార్క్ మోడ్|సిస్టమ్ డిఫాల్ట్|ఫోటో నాణ్యత|వీడియో నాణ్యత|అధికం|సమతుల్యం|కాంపాక్ట్|స్టాంప్ దిశ|SD కార్డ్‌లో సేవ్ చేయండి|ఫోటో రిపోర్ట్|ఫోటో షేర్ చేయండి|రిపోర్ట్‌లు|" +
            "ఎలా ఉపయోగించాలి|యాప్‌ను షేర్ చేయండి|యాప్‌ను రేట్ చేయండి|గోప్యతా విధానం|యాప్ వెర్షన్|యాప్ అనుమతులు|మ్యాప్ రకం|సాధారణం|శాటిలైట్|చిన్న చిరునామా|పూర్తి చిరునామా|దేశ జెండా|" +
            "తేదీ & సమయం|టైమ్ జోన్|కంపెనీ పేరు|ప్రాజెక్ట్ పేరు|సైట్ నోట్స్|వ్యక్తి పేరు|సంప్రదింపు నంబర్|దిక్సూచి|ఎత్తు|ఖచ్చితత్వం|స్టాంప్ సెట్టింగ్‌లు|ఫాంట్ శైలి|" +
            "స్టాంప్ పరిమాణం|స్టాంప్ స్థానం|చిన్నది|మధ్యస్థం|పెద్దది|కింద|పైన|అనుకూల ఫార్మాట్|ఈ ఫార్మాట్ చెల్లదు|సేవ్ చేసిన చిరునామా|GPS వెతుకుతోంది…|అన్నీ|" +
            "ఫోటోలు|వీడియోలు|తెలియని లొకేషన్|ఫోన్ స్టోరేజ్|GPS లొకేషన్ స్టాంప్‌తో ఫోటోలు తీయడానికి మీ కెమెరా మరియు లొకేషన్ యాక్సెస్ అవసరం.|ప్రకటనలను తీసివేయండి|10 నిమిషాల పాటు ప్రకటనలు లేకుండా యాప్‌ను ఉపయోగించండి|10 నిమిషాలు ప్రారంభించండి|ప్రకటనలు లేని సమయం ఆన్‌లో ఉంది|సరే",
        "ml" to
            "ഫോട്ടോ ഷെയർ|ഫോട്ടോ|വീഡിയോ|റിപ്പോർട്ടുകൾ|പ്രിവ്യൂ|വിലാസം മാറ്റുക|സ്റ്റോറേജ്|ടെംപ്ലേറ്റ്|വിലാസം എഡിറ്റ് ചെയ്യുക|സ്വമേധയാ ലൊക്കേഷൻ ചേർക്കുക|സഹായം|ലൊക്കേഷനുകൾ ഇമ്പോർട്ട് ചെയ്യുക|" +
            "ലൊക്കേഷനുകൾ എക്സ്പോർട്ട് ചെയ്യുക|കണ്ടെത്തിയ വിലാസം|സേവ് ചെയ്ത വിലാസങ്ങൾ|സ്ഥലം തിരയുക|തിരയുക|വിലാസത്തിന്റെ പേര്|അക്ഷാംശം|രേഖാംശം|പരിധി (മീറ്ററിൽ)|ലൊക്കേഷൻ|ക്യാമറ ആക്സസ്|ലൊക്കേഷൻ ആക്സസ്|" +
            "എന്റെ ഫയലുകൾ|ഫയലിന്റെ പേര്|ക്രമീകരണങ്ങൾ|സേവ് ചെയ്യുക|റദ്ദാക്കുക|അടയ്ക്കുക|പ്രയോഗിക്കുക|ഇല്ലാതാക്കുക|ഷെയർ ചെയ്യുക|ഭാഷ|ആപ്പ് തീം|ലൈറ്റ് മോഡ്|" +
            "ഡാർക്ക് മോഡ്|സിസ്റ്റം ഡിഫോൾട്ട്|ഫോട്ടോ നിലവാരം|വീഡിയോ നിലവാരം|ഉയർന്നത്|സന്തുലിതം|കോംപാക്റ്റ്|സ്റ്റാമ്പ് ദിശ|SD കാർഡിൽ സേവ് ചെയ്യുക|ഫോട്ടോ റിപ്പോർട്ട്|ഫോട്ടോ ഷെയർ ചെയ്യുക|റിപ്പോർട്ടുകൾ|" +
            "എങ്ങനെ ഉപയോഗിക്കാം|ആപ്പ് ഷെയർ ചെയ്യുക|ആപ്പ് റേറ്റ് ചെയ്യുക|സ്വകാര്യതാ നയം|ആപ്പ് പതിപ്പ്|ആപ്പ് അനുമതികൾ|മാപ്പ് തരം|സാധാരണം|സാറ്റലൈറ്റ്|ചുരുക്ക വിലാസം|പൂർണ്ണ വിലാസം|രാജ്യത്തിന്റെ പതാക|" +
            "തീയതിയും സമയവും|സമയ മേഖല|കമ്പനിയുടെ പേര്|പ്രോജക്റ്റിന്റെ പേര്|സൈറ്റ് കുറിപ്പുകൾ|വ്യക്തിയുടെ പേര്|ബന്ധപ്പെടാനുള്ള നമ്പർ|കോമ്പസ്|ഉയരം|കൃത്യത|സ്റ്റാമ്പ് ക്രമീകരണങ്ങൾ|ഫോണ്ട് ശൈലി|" +
            "സ്റ്റാമ്പ് വലുപ്പം|സ്റ്റാമ്പ് സ്ഥാനം|ചെറുത്|ഇടത്തരം|വലുത്|താഴെ|മുകളിൽ|ഇഷ്ടാനുസൃത ഫോർമാറ്റ്|ഈ ഫോർമാറ്റ് സാധുവല്ല|സേവ് ചെയ്ത വിലാസം|GPS തിരയുന്നു…|എല്ലാം|" +
            "ഫോട്ടോകൾ|വീഡിയോകൾ|അജ്ഞാത ലൊക്കേഷൻ|ഫോൺ സ്റ്റോറേജ്|GPS ലൊക്കേഷൻ സ്റ്റാമ്പോടെ ഫോട്ടോകൾ എടുക്കാൻ നിങ്ങളുടെ ക്യാമറയും ലൊക്കേഷനും ആക്സസ് ചെയ്യണം.|പരസ്യങ്ങൾ നീക്കുക|10 മിനിറ്റ് പരസ്യങ്ങളില്ലാതെ ആപ്പ് ഉപയോഗിക്കുക|10 മിനിറ്റ് ആരംഭിക്കുക|പരസ്യരഹിത സമയം ഓണാണ്|ശരി",
        "pa" to
            "ਫ਼ੋਟੋ ਸਾਂਝੀ ਕਰੋ|ਫ਼ੋਟੋ|ਵੀਡੀਓ|ਰਿਪੋਰਟਾਂ|ਪੂਰਵਦਰਸ਼ਨ|ਪਤਾ ਬਦਲੋ|ਸਟੋਰੇਜ|ਟੈਂਪਲੇਟ|ਪਤਾ ਸੋਧੋ|ਹੱਥੀਂ ਟਿਕਾਣਾ ਜੋੜੋ|ਮਦਦ|ਟਿਕਾਣੇ ਆਯਾਤ ਕਰੋ|" +
            "ਟਿਕਾਣੇ ਨਿਰਯਾਤ ਕਰੋ|ਪਛਾਣਿਆ ਪਤਾ|ਸੰਭਾਲੇ ਪਤੇ|ਖੇਤਰ ਖੋਜੋ|ਖੋਜੋ|ਪਤੇ ਦਾ ਨਾਮ|ਅਕਸ਼ਾਂਸ਼|ਰੇਖਾਂਸ਼|ਘੇਰਾ (ਮੀਟਰ ਵਿੱਚ)|ਟਿਕਾਣਾ|ਕੈਮਰਾ ਪਹੁੰਚ|ਟਿਕਾਣਾ ਪਹੁੰਚ|" +
            "ਮੇਰੀਆਂ ਫ਼ਾਈਲਾਂ|ਫ਼ਾਈਲ ਦਾ ਨਾਮ|ਸੈਟਿੰਗਾਂ|ਸੰਭਾਲੋ|ਰੱਦ ਕਰੋ|ਬੰਦ ਕਰੋ|ਲਾਗੂ ਕਰੋ|ਮਿਟਾਓ|ਸਾਂਝਾ ਕਰੋ|ਭਾਸ਼ਾ|ਐਪ ਥੀਮ|ਲਾਈਟ ਮੋਡ|" +
            "ਡਾਰਕ ਮੋਡ|ਸਿਸਟਮ ਡਿਫ਼ਾਲਟ|ਫ਼ੋਟੋ ਗੁਣਵੱਤਾ|ਵੀਡੀਓ ਗੁਣਵੱਤਾ|ਉੱਚ|ਸੰਤੁਲਿਤ|ਸੰਖੇਪ|ਸਟੈਂਪ ਦੀ ਦਿਸ਼ਾ|SD ਕਾਰਡ ਵਿੱਚ ਸੰਭਾਲੋ|ਫ਼ੋਟੋ ਰਿਪੋਰਟ|ਫ਼ੋਟੋ ਸਾਂਝੀ ਕਰੋ|ਰਿਪੋਰਟਾਂ|" +
            "ਵਰਤਣ ਦਾ ਤਰੀਕਾ|ਐਪ ਸਾਂਝੀ ਕਰੋ|ਐਪ ਨੂੰ ਰੇਟ ਕਰੋ|ਪਰਦੇਦਾਰੀ ਨੀਤੀ|ਐਪ ਵਰਜਨ|ਐਪ ਇਜਾਜ਼ਤਾਂ|ਨਕਸ਼ੇ ਦੀ ਕਿਸਮ|ਆਮ|ਸੈਟੇਲਾਈਟ|ਛੋਟਾ ਪਤਾ|ਪੂਰਾ ਪਤਾ|ਦੇਸ਼ ਦਾ ਝੰਡਾ|" +
            "ਮਿਤੀ ਅਤੇ ਸਮਾਂ|ਸਮਾਂ ਖੇਤਰ|ਕੰਪਨੀ ਦਾ ਨਾਮ|ਪ੍ਰੋਜੈਕਟ ਦਾ ਨਾਮ|ਸਾਈਟ ਨੋਟਸ|ਵਿਅਕਤੀ ਦਾ ਨਾਮ|ਸੰਪਰਕ ਨੰਬਰ|ਕੰਪਾਸ|ਉਚਾਈ|ਸ਼ੁੱਧਤਾ|ਸਟੈਂਪ ਸੈਟਿੰਗਾਂ|ਫ਼ੌਂਟ ਸ਼ੈਲੀ|" +
            "ਸਟੈਂਪ ਦਾ ਆਕਾਰ|ਸਟੈਂਪ ਦੀ ਥਾਂ|ਛੋਟਾ|ਦਰਮਿਆਨਾ|ਵੱਡਾ|ਹੇਠਾਂ|ਉੱਪਰ|ਕਸਟਮ ਫ਼ਾਰਮੈਟ|ਇਹ ਫ਼ਾਰਮੈਟ ਵੈਧ ਨਹੀਂ ਹੈ|ਸੰਭਾਲਿਆ ਪਤਾ|GPS ਖੋਜਿਆ ਜਾ ਰਿਹਾ ਹੈ…|ਸਭ|" +
            "ਫ਼ੋਟੋਆਂ|ਵੀਡੀਓ|ਅਣਜਾਣ ਟਿਕਾਣਾ|ਫ਼ੋਨ ਸਟੋਰੇਜ|GPS ਟਿਕਾਣਾ ਸਟੈਂਪ ਨਾਲ ਫ਼ੋਟੋਆਂ ਖਿੱਚਣ ਲਈ ਸਾਨੂੰ ਤੁਹਾਡੇ ਕੈਮਰੇ ਅਤੇ ਟਿਕਾਣੇ ਤੱਕ ਪਹੁੰਚ ਚਾਹੀਦੀ ਹੈ।|ਇਸ਼ਤਿਹਾਰ ਹਟਾਓ|10 ਮਿੰਟ ਲਈ ਬਿਨਾਂ ਇਸ਼ਤਿਹਾਰ ਐਪ ਵਰਤੋ|10 ਮਿੰਟ ਸ਼ੁਰੂ ਕਰੋ|ਬਿਨਾਂ ਇਸ਼ਤਿਹਾਰ ਸਮਾਂ ਚਾਲੂ ਹੈ|ਠੀਕ ਹੈ",
    )

    internal val keys: List<String> by lazy { KEYS.split("|") }
    internal fun row(code: String): List<String>? = ROWS[code]?.split("|")

    // Only the language in use is unpacked.
    @Volatile
    private var active: Pair<String, Map<String, String>> = "en" to emptyMap()

    fun translate(code: String, text: String): String {
        if (active.first != code) {
            active = code to
                MoreUiTranslations.keys.zip(MoreUiTranslations.row(code).orEmpty()).toMap() +
                ExtraUiTranslations.keys.zip(ExtraUiTranslations.row(code).orEmpty()).toMap() +
                keys.zip(row(code).orEmpty()).toMap()
        }
        return active.second[text] ?: text
    }

    /** Fills the labels a hand-written [AppStrings] entry leaves in English. */
    fun complete(code: String, strings: AppStrings): AppStrings {
        fun t(text: String) = translate(code, text)
        return strings.copy(
            enablePermissionsSubtitle = t(strings.enablePermissionsSubtitle),
            cameraAccess = t(strings.cameraAccess),
            locationAccess = t(strings.locationAccess),
            privacyPolicy = t(strings.privacyPolicy),
            modeSharePhoto = t(strings.modeSharePhoto),
            modePhoto = t(strings.modePhoto),
            modeVideo = t(strings.modeVideo),
            modeReports = t(strings.modeReports),
            actionPreview = t(strings.actionPreview),
            actionAddressEdit = t(strings.actionAddressEdit),
            actionStorage = t(strings.actionStorage),
            actionTemplate = t(strings.actionTemplate),
            editAddressTitle = t(strings.editAddressTitle),
            addManualLocationTitle = t(strings.addManualLocationTitle),
            help = t(strings.help),
            importLocations = t(strings.importLocations),
            exportLocations = t(strings.exportLocations),
            detectedAddress = t(strings.detectedAddress),
            savedAddresses = t(strings.savedAddresses),
            searchForArea = t(strings.searchForArea),
            addressNameLabel = t(strings.addressNameLabel),
            latitudeLabel = t(strings.latitudeLabel),
            longitudeLabel = t(strings.longitudeLabel),
            rangeLabel = t(strings.rangeLabel),
            locationLabel = t(strings.locationLabel),
            templatesTitle = t(strings.templatesTitle),
            myFilesTitle = t(strings.myFilesTitle),
            settingsTitle = t(strings.settingsTitle),
            fileNameTitle = t(strings.fileNameTitle),
            splashSubtitle = t(strings.splashSubtitle),
            splashHero1 = t(strings.splashHero1),
            splashHero2 = t(strings.splashHero2),
            splashHero3 = t(strings.splashHero3),
            appVersionPrefix = t(strings.appVersionPrefix),
            chooseLanguageSubtitle = t(strings.chooseLanguageSubtitle),
            indianLanguages = t(strings.indianLanguages),
            cameraAccessDesc = t(strings.cameraAccessDesc),
            locationAccessDesc = t(strings.locationAccessDesc),
            legalAgreementPrefix = t(strings.legalAgreementPrefix),
            termsOfService = t(strings.termsOfService),
            legalAnd = t(strings.legalAnd),
            emptySavedAddressesPart1 = t(strings.emptySavedAddressesPart1),
            emptySavedAddressesPart2 = t(strings.emptySavedAddressesPart2),
            line1Label = t(strings.line1Label),
            line2Label = t(strings.line2Label),
            line3Label = t(strings.line3Label),
            unsavedChangesTitle = t(strings.unsavedChangesTitle),
            unsavedChangesBody = t(strings.unsavedChangesBody),
            saveAndExit = t(strings.saveAndExit),
            discardChanges = t(strings.discardChanges),
            keepEditing = t(strings.keepEditing)
        )
    }
}
