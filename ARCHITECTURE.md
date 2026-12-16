# Architecture

## الطبقات
```text
UI (Compose + ViewModel)
        ↓
Repository
        ↓
Room DAOs / SQLite
```

- **Presentation:** شاشات Compose وحالة `StateFlow` غير قابلة للتعديل.
- **Data:** كيانات Room وDAO وRepository مركزي.
- **DI:** Hilt يوفر قاعدة البيانات وDAO والRepository.
- **Navigation:** مسارات `@Serializable` في Navigation Compose.

## تدفق البيانات
1. ViewModel يشترك في Flow من Repository.
2. Repository يقرأ من Room على Dispatchers.IO تلقائيًا.
3. أي تعديل يُحفظ في Room ثم يعود كتدفق جديد إلى الواجهة.
4. شاشات المعاينة والتصدير تقرأ نفس المصدر، لذا تعرض دائمًا أحدث بيانات.

## الجداول
- `projects`: بيانات المشروع وسياقه.
- `screens`: شاشات المشروع وإحداثياتها في المخطط.
- `components`: عناصر الواجهة وإجراءاتها.
- `api_nodes`: عقد API الخاصة بالمشروع.

الحذف متسلسل: حذف المشروع يحذف شاشاته ومكوناته، وحذف الشاشة يحذف مكوناتها.

## الحالة والاستمرارية
- التعديلات في المحرر تُحفظ مباشرة في Room.
- معاينة التنقل تحفظ الشاشة الحالية وسجل الرجوع في `SavedStateHandle`.
- لا توجد بيانات تجريبية ثابتة؛ كل ما يظهر للمستخدم ناتج عن مشاريعه الفعلية.
