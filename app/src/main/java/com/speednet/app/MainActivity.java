package com.speednet.app;

import android.app.*;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int navy=Color.rgb(10,22,48), panel=Color.rgb(20,37,68), gold=Color.rgb(226,184,92), blue=Color.rgb(48,151,220);
    private DB db; private LinearLayout root, body; private String section="home";
    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(navy);getWindow().setNavigationBarColor(navy);db=new DB(this); if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},77); showHome();}
    private TextView txt(String s,int z,int c){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(14,10,14,10);return t;}
    private Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextColor(navy);b.setAllCaps(false);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));return b;}
    private void base(String title){ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(16,14,16,24);root.setBackgroundColor(navy);root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);sc.addView(root);setContentView(sc);
        TextView h=txt("◈  SPEED NET",25,gold);h.setTypeface(null,Typeface.BOLD);root.addView(h);root.addView(txt(title,19,Color.WHITE));
        body=new LinearLayout(this);body.setOrientation(1);root.addView(body);}
    private void action(String label,Runnable r){Button b=btn(label);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,7,0,7);body.addView(b,p);b.setOnClickListener(v->r.run());}
    private void showHome(){section="home";base("إدارة النشاط والخدمات");int customers=db.count("customers"),jobs=db.count("jobs"),appointments=db.count("appointments"),income=db.sum("transactions","amount","kind='دخل'"),expense=db.sum("transactions","amount","kind='مصروف'");
        TextView stats=txt("العملاء: "+customers+"     أوامر الشغل: "+jobs+"\nالمواعيد: "+appointments+"\nالإيرادات: "+income+" ج.م   المصروفات: "+expense+" ج.م\nصافي الحركة: "+(income-expense)+" ج.م",16,Color.WHITE);stats.setBackgroundColor(panel);body.addView(stats);
        action("👥 العملاء",()->showList("customers"));action("🌐 اشتراكات الإنترنت",()->showList("subscriptions"));action("🛠 الصيانة والتركيبات",()->showList("jobs"));action("📅 المواعيد والتذكيرات",()->showList("appointments"));action("👨‍🔧 الفنيون",()->showList("technicians"));action("📦 المخزون وقطع الغيار",()->showList("inventory"));action("🛒 متجر المنتجات وإدارة الأصناف",()->showList("products"));action("🛍 تصفح المتجر واختيار المنتجات",()->browseStore());action("📲 واجهة العميل وطلبات الخدمات",()->startActivity(new Intent(this,ClientActivity.class)));action("📨 طلبات العملاء الواردة",()->showList("customer_requests"));action("🧾 طلبات المتجر",()->showList("store_orders"));action("🧾 الفواتير والتحصيلات",()->showList("invoices"));action("💰 الإيرادات والمصروفات",()->showList("transactions"));action("🌐 الشبكة والراوترات",()->network());action("📡 عناوين IP والقنوات والترددات",()->networkInventory());action("💵 أسعار التركيب والصيانة",()->servicePrices());action("🔄 تحديث لوحة التحكم",()->showHome());
        body.addView(txt("الخدمات: إنترنت وشبكات • كاميرات • دش وريسيفرات • شاشات • تمديد كابلات • صيانة عامة",14,0xFFD5DCE8));}
    private String table(String key){switch(key){case "customer_requests":return "customer_requests";case "customers":return "customers";case "subscriptions":return "subscriptions";case "jobs":return "jobs";case "appointments":return "appointments";case "technicians":return "technicians";case "inventory":return "inventory";case "products":return "products";case "store_orders":return "store_orders";case "invoices":return "invoices";default:return "transactions";}}
    private String title(String key){switch(key){case "customer_requests":return "طلبات العملاء الواردة";case "customers":return "العملاء";case "subscriptions":return "اشتراكات الإنترنت";case "jobs":return "طلبات الصيانة والتركيب";case "appointments":return "المواعيد والتذكيرات";case "technicians":return "الفنيون";case "inventory":return "المخزون";case "products":return "متجر المنتجات";case "store_orders":return "طلبات المتجر";case "invoices":return "الفواتير والتحصيلات";default:return "الحسابات والحركة المالية";}}
    private void showList(String key){showList(key,"");}
    private void showList(String key,String query){section=key;base(title(key));
        EditText search=field(body,"بحث بالاسم أو الهاتف أو العنوان أو الحالة");
        action("بحث",()->showList(key,search.getText().toString().trim()));
        if(!key.equals("customer_requests"))action("＋ إضافة جديد",()->addDialog(key));action("↻ تحديث القائمة",()->showList(key));action("⌂ الرئيسية",()->showHome());
        Cursor c=db.searchList(table(key),query);if(c.getCount()==0)body.addView(txt(query.isEmpty()?"لا توجد سجلات حتى الآن":"لا توجد نتائج مطابقة للبحث",15,0xFFB7C1D1));
        while(c.moveToNext()){String line=c.getString(1);if(key.equals("customer_requests"))line+="\nالهاتف: "+c.getString(2)+" • "+c.getString(3)+"\nالقسم: "+c.getString(4)+" • النوع: "+c.getString(5)+"\nالتفاصيل: "+c.getString(6)+"\nالموعد: "+c.getString(7)+" • الحالة: "+c.getString(8);
            else if(key.equals("customers"))line+="\nهاتف: "+c.getString(2)+" • "+c.getString(3);
            else if(key.equals("subscriptions"))line+="\nالباقة: "+c.getString(2)+" • السرعة: "+c.getString(3)+"\nمن: "+c.getString(4)+" إلى: "+c.getString(5)+" • "+c.getString(7);
            else if(key.equals("jobs"))line+="\nالعميل: "+c.getString(2)+" • الحالة: "+c.getString(5)+"\nالموعد: "+c.getString(4)+" • التكلفة: "+c.getString(6);
            else if(key.equals("appointments"))line+="\n"+c.getString(2)+" • "+c.getString(3);
            else if(key.equals("transactions"))line+="\n"+c.getString(2)+" • "+c.getString(3)+" ج.م • "+c.getString(4);
            else if(key.equals("inventory"))line+="\nالكمية: "+c.getString(2)+" • سعر: "+c.getString(3);
            else if(key.equals("products"))line+="\nالقسم: "+c.getString(2)+" • السعر: "+c.getString(4)+" ج.م • المتاح: "+c.getString(5);
            else if(key.equals("store_orders"))line+="\nالعميل: "+c.getString(2)+" • الهاتف: "+c.getString(3)+" • الكمية: "+c.getString(4)+" • الحالة: "+c.getString(5)+" • الإجمالي: "+c.getString(6)+" ج.م";
            else if(key.equals("invoices"))line+="\n"+c.getString(2)+" • الإجمالي: "+c.getString(3)+" ج.م • المدفوع: "+c.getString(4)+" ج.م • المتبقي: "+(c.getDouble(3)-c.getDouble(4))+" ج.م • "+c.getString(5);
            else line+="\n"+c.getString(2);
            final int id=c.getInt(0);LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(8,8,8,8);card.setBackgroundColor(panel);TextView t=txt(line,15,Color.WHITE);card.addView(t);
            if(!key.equals("invoices")&&!key.equals("customer_requests")){Button edit=btn("تعديل السجل");edit.setOnClickListener(v->editDialog(key,id));card.addView(edit);}else if(key.equals("invoices")){Button pay=btn("＋ تسجيل دفعة");pay.setOnClickListener(v->paymentDialog(id));card.addView(pay);}
            if(key.equals("customer_requests")){Button done=btn("تحديد الطلب كمكتمل");done.setOnClickListener(v->{db.updateRequestStatus(id,"مكتمل");showList(key);});card.addView(done);}
            if(!key.equals("invoices")){Button del=btn(key.equals("store_orders")?"إلغاء الطلب وإرجاع المخزون":"حذف السجل");del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage(key.equals("store_orders")?"تأكيد إلغاء الطلب وإرجاع المخزون؟":"تأكيد حذف السجل؟").setNegativeButton("إلغاء",null).setPositiveButton(key.equals("store_orders")?"تأكيد الإلغاء":"حذف",(d,w)->{db.delete(table(key),id);showList(key);}).show());card.addView(del);}LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,6,0,6);body.addView(card,p);}
        c.close();}
    private EditText field(LinearLayout box,String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTextColor(Color.WHITE);e.setHintTextColor(0xFFB7C1D1);e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));box.addView(e);return e;}
    private void addDialog(String key){LinearLayout box=new LinearLayout(this);box.setPadding(18,4,18,4);box.setOrientation(1);box.setBackgroundColor(navy);EditText a=null,b=null,c=null,d=null,e=null,f=null;
        if(key.equals("customers")){a=field(box,"اسم العميل");b=field(box,"رقم الهاتف");c=field(box,"العنوان");}
        else if(key.equals("subscriptions")){a=field(box,"اسم العميل");b=field(box,"اسم الباقة");c=field(box,"السرعة");d=field(box,"تاريخ البداية YYYY-MM-DD");e=field(box,"تاريخ الانتهاء YYYY-MM-DD");f=field(box,"السعر بالجنيه");}
        else if(key.equals("jobs")){a=field(box,"نوع الخدمة / وصف العمل");b=field(box,"اسم العميل");c=field(box,"اسم الفني");d=field(box,"موعد الزيارة مثال 2026-12-10 17:00");e=field(box,"الحالة (جديد / محدد / جاري / مكتمل)");f=field(box,"التكلفة بالجنيه");}
        else if(key.equals("appointments")){a=field(box,"عنوان التذكير أو الموعد");b=field(box,"التاريخ والوقت مثال 2026-12-10 17:00");c=field(box,"ملاحظات / رقم العميل");}
        else if(key.equals("transactions")){a=field(box,"وصف العملية");b=field(box,"المبلغ بالجنيه");c=field(box,"النوع: دخل أو مصروف");}
        else if(key.equals("inventory")){a=field(box,"اسم الصنف");b=field(box,"الكمية");c=field(box,"سعر الوحدة");}
        else if(key.equals("products")){a=field(box,"اسم المنتج");b=field(box,"القسم");c=field(box,"كود المنتج");d=field(box,"السعر بالجنيه");e=field(box,"الكمية المتاحة");f=field(box,"المواصفات والتفاصيل");}
        else if(key.equals("store_orders")){a=field(box,"اسم المنتج");b=field(box,"اسم العميل");c=field(box,"رقم الهاتف");d=field(box,"الكمية");e=field(box,"الحالة (جديد / قيد التجهيز / تم التسليم)");f=field(box,"الإجمالي بالجنيه");}
        else if(key.equals("invoices")){a=field(box,"اسم العميل");b=field(box,"وصف الفاتورة");c=field(box,"إجمالي الفاتورة بالجنيه");d=field(box,"المبلغ المدفوع الآن (اختياري)");}
        else {a=field(box,"اسم الفني");b=field(box,"رقم الهاتف");c=field(box,"التخصص");}
        final EditText fa=a, fb=b, fc=c, fd=d, fe=e, ff=f;
        new AlertDialog.Builder(this).setTitle("إضافة — "+title(key)).setView(box).setNegativeButton("إلغاء",null).setPositiveButton("حفظ",(dialog,w)->{
            if(fa.getText().toString().trim().isEmpty()){toast("اكتب الاسم أو الوصف أولاً");return;}
            if(key.equals("customers"))db.addCustomer(fa.getText().toString(),val(fb),val(fc));
            else if(key.equals("subscriptions"))db.addSubscription(val(fa),val(fb),val(fc),val(fd),val(fe),number(val(ff)));
            else if(key.equals("jobs"))db.addJob(fa.getText().toString(),val(fb),val(fc),val(fd),empty(val(fe),"جديد"),number(val(ff)));
            else if(key.equals("appointments")){db.addAppointment(fa.getText().toString(),val(fb),val(fc));scheduleReminder(fa.getText().toString(),val(fb),val(fc));}
            else if(key.equals("transactions"))db.addTransaction(fa.getText().toString(),number(val(fb)),empty(val(fc),"دخل"));
            else if(key.equals("inventory"))db.addInventory(fa.getText().toString(),number(val(fb)),number(val(fc)));
            else if(key.equals("products"))db.addProduct(val(fa),val(fb),val(fc),number(val(fd)),number(val(fe)),val(ff));
            else if(key.equals("store_orders")){
                if(!db.addStoreOrder(val(fa),val(fb),val(fc),number(val(fd)),empty(val(fe),"جديد"))){return;}
            }
            else if(key.equals("invoices")){if(!db.addInvoice(val(fa),val(fb),number(val(fc)),number(val(fd))))return;}
            else db.addTechnician(fa.getText().toString(),val(fb),val(fc));
            showList(key);
        }).show();}
    private void paymentDialog(int invoiceId){EditText amount=new EditText(this);amount.setSingleLine(true);amount.setInputType(8194);amount.setHint("قيمة الدفعة بالجنيه");new AlertDialog.Builder(this).setTitle("تسجيل تحصيل").setView(amount).setNegativeButton("إلغاء",null).setPositiveButton("حفظ الدفعة",(d,w)->{if(db.addPayment(invoiceId,number(amount.getText().toString().trim())))showList("invoices");}).show();}
    private void editDialog(String key,int id){
        if(key.equals("invoices")){new AlertDialog.Builder(this).setMessage("لا يمكن تعديل إجمالي الفاتورة بعد تسجيل التحصيل؛ سجل دفعة أو أنشئ فاتورة تصحيحية حفاظًا على الحسابات.").setPositiveButton("حسنًا",null).show();return;}
        if(key.equals("store_orders")){new AlertDialog.Builder(this).setMessage("تعديل تفاصيل الطلب بعد خصم المخزون قد يسبب اختلافًا في الحسابات. لإلغاء الطلب استخدم زر إلغاء الطلب وإرجاع المخزون.").setPositiveButton("حسنًا",null).show();return;}
        Cursor row=db.get(table(key),id);if(!row.moveToFirst()){row.close();return;}
        LinearLayout box=new LinearLayout(this);box.setPadding(18,4,18,4);box.setOrientation(1);box.setBackgroundColor(navy);
        EditText[] inputs;
        String[] cols;
        if(key.equals("customers")) cols=new String[]{"name","phone","address"};
        else if(key.equals("subscriptions")) cols=new String[]{"customer","plan","speed","start_at","end_at","price","status"};
        else if(key.equals("jobs")) cols=new String[]{"title","customer","technician","visit","status","cost"};
        else if(key.equals("appointments")) cols=new String[]{"title","when_at","notes"};
        else if(key.equals("transactions")) cols=new String[]{"title","amount","kind"};
        else if(key.equals("inventory")) cols=new String[]{"name","qty","price"};
        else if(key.equals("products")) cols=new String[]{"name","category","sku","price","qty","details"};
        else if(key.equals("store_orders")) cols=new String[]{"product","customer","phone","qty","status","total"};
        else cols=new String[]{"name","phone","specialty"};
        inputs=new EditText[cols.length];
        String[] hints=key.equals("customers")?new String[]{"اسم العميل","رقم الهاتف","العنوان"}:
            key.equals("subscriptions")?new String[]{"اسم العميل","اسم الباقة","السرعة","تاريخ البداية","تاريخ الانتهاء","السعر بالجنيه","الحالة"}:
            key.equals("jobs")?new String[]{"نوع الخدمة / وصف العمل","اسم العميل","اسم الفني","موعد الزيارة","الحالة","التكلفة"}:
            key.equals("appointments")?new String[]{"عنوان الموعد","التاريخ والوقت","ملاحظات"}:
            key.equals("transactions")?new String[]{"وصف العملية","المبلغ","النوع: دخل أو مصروف"}:
            key.equals("inventory")?new String[]{"اسم الصنف","الكمية","سعر الوحدة"}:
            key.equals("products")?new String[]{"اسم المنتج","القسم","كود المنتج","السعر","الكمية","المواصفات"}:
            key.equals("store_orders")?new String[]{"اسم المنتج","اسم العميل","رقم الهاتف","الكمية","الحالة","الإجمالي"}:new String[]{"اسم الفني","رقم الهاتف","التخصص"};
        for(int i=0;i<cols.length;i++){inputs[i]=field(box,hints[i]);int ix=row.getColumnIndex(cols[i]);if(ix>=0)inputs[i].setText(row.getString(ix));}
        row.close();
        new AlertDialog.Builder(this).setTitle("تعديل — "+title(key)).setView(box).setNegativeButton("إلغاء",null)
            .setPositiveButton("حفظ التعديلات",(d,w)->{db.updateRecord(key,id,cols,inputs);showList(key);}).show();
    }
    private String val(EditText e){return e==null?"":e.getText().toString().trim();}
    private String empty(String s,String d){return s.isEmpty()?d:s;}
    private double number(String s){try{return Double.parseDouble(s);}catch(Exception ex){return 0;}}

    private void scheduleReminder(String title,String when,String note){
        try{
            java.util.Date date=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).parse(when);
            if(date==null || date.getTime()<=System.currentTimeMillis()){toast("تم حفظ الموعد؛ اكتب موعدًا مستقبليًا بصيغة السنة-الشهر-اليوم ساعة:دقيقة للتنبيه");return;}
            Intent intent=new Intent(this,ReminderReceiver.class);intent.putExtra("title",title);intent.putExtra("note",note);
            int id=(title+when).hashCode() & 0x7fffffff;PendingIntent pi=PendingIntent.getBroadcast(this,id,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarm=(AlarmManager)getSystemService(ALARM_SERVICE);alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,date.getTime(),pi);
            toast("تم حفظ الموعد وضبط التنبيه");
        }catch(Exception ex){toast("تم حفظ الموعد، لكن صيغة التاريخ غير صحيحة للتنبيه");}
    }
    private void browseStore(){
        base("متجر Speed Net — اختر المنتج");
        action("⌂ الرئيسية",()->showHome());
        Cursor products=db.list("products");
        if(products.getCount()==0)body.addView(txt("المتجر فارغ حاليًا. أضف المنتجات من إدارة الأصناف أولاً.",15,0xFFB7C1D1));
        while(products.moveToNext()){
            int id=products.getInt(0);String name=products.getString(1),category=products.getString(2),details=products.getString(6);
            double price=products.getDouble(4),qty=products.getDouble(5);
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(10,10,10,10);card.setBackgroundColor(panel);
            card.addView(txt(name+"\\nالقسم: "+category+" • السعر: "+price+" ج.م • المتاح: "+qty+"\\n"+details,15,Color.WHITE));
            Button choose=btn(qty>0?"اختيار المنتج وطلبه":"غير متاح — نفد المخزون");choose.setEnabled(qty>0);choose.setOnClickListener(v->orderProductDialog(id));card.addView(choose);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,6,0,6);body.addView(card,p);
        }
        products.close();
    }
    private void orderProductDialog(int productId){
        Cursor p=db.get("products",productId);if(!p.moveToFirst()){p.close();toast("المنتج لم يعد متاحًا");return;}
        String name=p.getString(p.getColumnIndex("name"));double price=p.getDouble(p.getColumnIndex("price"));double stock=p.getDouble(p.getColumnIndex("qty"));String details=p.getString(p.getColumnIndex("details"));p.close();
        if(stock<=0){toast("المنتج نفد من المخزون");return;}
        LinearLayout box=new LinearLayout(this);box.setPadding(18,4,18,4);box.setOrientation(1);box.setBackgroundColor(navy);
        box.addView(txt(name+" — "+price+" ج.م\\nالمتاح: "+stock+"\\n"+details,15,Color.WHITE));
        EditText customer=field(box,"اسم العميل");EditText phone=field(box,"رقم الهاتف");EditText quantity=field(box,"الكمية المطلوبة");quantity.setInputType(8194);quantity.setText("1");
        new AlertDialog.Builder(this).setTitle("طلب المنتج").setView(box).setNegativeButton("رجوع",null).setPositiveButton("تأكيد الطلب",(d,w)->{
            if(customer.getText().toString().trim().isEmpty()){toast("اكتب اسم العميل");return;}
            if(db.addStoreOrder(name,customer.getText().toString().trim(),phone.getText().toString().trim(),number(quantity.getText().toString().trim()),"جديد"))browseStore();
        }).show();
    }
    private void networkInventory(){
        base("دليل الشبكة — عناوين IP والقنوات");
        action("＋ إضافة جهاز / عنوان IP",()->{
            LinearLayout box=new LinearLayout(this);box.setPadding(18,4,18,4);box.setOrientation(1);box.setBackgroundColor(navy);
            EditText name=field(box,"اسم الجهاز أو نقطة التوزيع");EditText ip=field(box,"عنوان IP");EditText mac=field(box,"MAC Address");EditText type=field(box,"النوع: Router / Switch / AP / Camera");EditText channel=field(box,"القناة أو التردد");EditText location=field(box,"المكان / القطاع");EditText notes=field(box,"ملاحظات فنية");
            new AlertDialog.Builder(this).setTitle("إضافة بيانات الشبكة").setView(box).setNegativeButton("إلغاء",null).setPositiveButton("حفظ",(d,w)->{if(name.getText().toString().trim().isEmpty()||ip.getText().toString().trim().isEmpty()){toast("اكتب اسم الجهاز وعنوان IP");return;}db.addNetworkAsset(name.getText().toString(),ip.getText().toString(),val(mac),val(type),val(channel),val(location),val(notes));networkInventory();}).show();
        });
        action("⌂ الرئيسية",()->showHome());
        Cursor c=db.networkAssets();
        if(c.getCount()==0)body.addView(txt("لا توجد أجهزة مسجلة. أضف الراوترات والسويتشات ونقاط التوزيع لتسهيل الوصول إليها وقت الأعطال.",15,0xFFB7C1D1));
        while(c.moveToNext()){
            int id=c.getInt(0);String line=c.getString(1)+"\nIP: "+c.getString(2)+"\nMAC: "+c.getString(3)+" • النوع: "+c.getString(4)+"\nالقناة/التردد: "+c.getString(5)+" • المكان: "+c.getString(6)+"\n"+c.getString(7);
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(10,10,10,10);card.setBackgroundColor(panel);card.addView(txt(line,15,Color.WHITE));
            Button copy=btn("نسخ عنوان IP");copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("IP",c.getString(2)));toast("تم نسخ عنوان IP");});card.addView(copy);
            Button del=btn("حذف الجهاز");del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("حذف بيانات الجهاز؟").setNegativeButton("إلغاء",null).setPositiveButton("حذف",(a,b)->{db.deleteNetworkAsset(id);networkInventory();}).show());card.addView(del);body.addView(card);
        }
        c.close();
    }
    private void servicePrices(){
        base("أسعار الخدمات والتركيب والصيانة");
        action("＋ إضافة سعر خدمة",()->{
            LinearLayout box=new LinearLayout(this);box.setPadding(18,4,18,4);box.setOrientation(1);box.setBackgroundColor(navy);
            EditText service=field(box,"الخدمة: تركيب كاميرات / صيانة دش / تركيب شاشة...");EditText kind=field(box,"نوع السعر: تركيب / صيانة / معاينة / زيارة");EditText price=field(box,"السعر بالجنيه المصري");EditText unit=field(box,"وحدة الحساب: للقطعة / للزيارة / للمتر / ثابت");EditText notes=field(box,"شروط أو تفاصيل السعر");
            new AlertDialog.Builder(this).setTitle("إضافة سعر").setView(box).setNegativeButton("إلغاء",null).setPositiveButton("حفظ",(d,w)->{if(service.getText().toString().trim().isEmpty()||number(val(price))<=0){toast("اكتب اسم الخدمة وسعرًا صحيحًا");return;}db.addServicePrice(val(service),val(kind),number(val(price)),val(unit),val(notes));servicePrices();}).show();
        });
        action("⌂ الرئيسية",()->showHome());
        Cursor c=db.servicePrices();
        if(c.getCount()==0)body.addView(txt("لم تُضف أسعار بعد. أدخل أسعار التركيب والصيانة والمعاينة والزيارة، ويمكن تعديلها من الإدارة.",15,0xFFB7C1D1));
        while(c.moveToNext()){
            int id=c.getInt(0);String line=c.getString(1)+" — "+c.getString(2)+"\nالسعر: "+c.getDouble(3)+" ج.م • "+c.getString(4)+"\n"+c.getString(5);
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(10,10,10,10);card.setBackgroundColor(panel);card.addView(txt(line,15,Color.WHITE));
            Button del=btn("حذف السعر");del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("حذف السعر؟").setNegativeButton("إلغاء",null).setPositiveButton("حذف",(a,b)->{db.deleteServicePrice(id);servicePrices();}).show());card.addView(del);body.addView(card);
        }
        c.close();
    }
    private void network(){base("الشبكة والراوترات");body.addView(txt("قسم إعدادات الشبكة مخصص لربط آمن بخادم وسيط داخل الشبكة. لم يتم تفعيل أوامر MikroTik بعد، ولن نعرض حالة اتصال غير مختبرة.",15,Color.WHITE));action("إضافة بيانات جهاز للشبكة",()->new AlertDialog.Builder(this).setMessage("أضف جهاز الراوتر أو السيرفر من قسم الفنيين/الملاحظات مؤقتاً. الربط الفعلي يتطلب إعداد عنوان الخادم ومفتاح اتصال آمن واختبار RouterOS 6 أو 7.").setPositiveButton("حسنًا",null).show());action("⌂ الرئيسية",()->showHome());}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"speednet.db",null,7);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE customers(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,phone TEXT,address TEXT)");
            d.execSQL("CREATE TABLE subscriptions(id INTEGER PRIMARY KEY AUTOINCREMENT,customer TEXT,plan TEXT,speed TEXT,start_at TEXT,end_at TEXT,price REAL,status TEXT DEFAULT 'نشط')");
            d.execSQL("CREATE TABLE jobs(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT,customer TEXT,technician TEXT,visit TEXT,status TEXT,cost REAL)");
            d.execSQL("CREATE TABLE appointments(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT,when_at TEXT,notes TEXT)");
            d.execSQL("CREATE TABLE technicians(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,phone TEXT,specialty TEXT)");
            d.execSQL("CREATE TABLE inventory(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,qty REAL,price REAL)");
            d.execSQL("CREATE TABLE transactions(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT,amount REAL,kind TEXT,created TEXT,order_id INTEGER,product_id INTEGER)");
            d.execSQL("CREATE TABLE products(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,category TEXT,sku TEXT,price REAL,qty REAL,details TEXT)");
            d.execSQL("CREATE TABLE store_orders(id INTEGER PRIMARY KEY AUTOINCREMENT,product TEXT,customer TEXT,phone TEXT,qty REAL,status TEXT,total REAL,created TEXT,product_id INTEGER)");
            d.execSQL("CREATE TABLE invoices(id INTEGER PRIMARY KEY AUTOINCREMENT,customer TEXT,description TEXT,total REAL,paid REAL,status TEXT,created TEXT)");
            d.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT,invoice_id INTEGER,amount REAL,created TEXT)");
            d.execSQL("CREATE TABLE network_assets(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,ip TEXT,mac TEXT,type TEXT,channel TEXT,location TEXT,notes TEXT)");
            d.execSQL("CREATE TABLE service_prices(id INTEGER PRIMARY KEY AUTOINCREMENT,service TEXT,kind TEXT,price REAL,unit TEXT,notes TEXT)");
            d.execSQL("CREATE TABLE customer_requests(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,phone TEXT,address TEXT,category TEXT,kind TEXT,details TEXT,visit TEXT,status TEXT DEFAULT 'جديد',created TEXT DEFAULT CURRENT_TIMESTAMP)");}
        public void onUpgrade(SQLiteDatabase d,int o,int n){
            if(o<2)d.execSQL("CREATE TABLE IF NOT EXISTS subscriptions(id INTEGER PRIMARY KEY AUTOINCREMENT,customer TEXT,plan TEXT,speed TEXT,start_at TEXT,end_at TEXT,price REAL,status TEXT DEFAULT 'نشط')");
            if(o<3){
                d.execSQL("CREATE TABLE IF NOT EXISTS products(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,category TEXT,sku TEXT,price REAL,qty REAL,details TEXT)");
                d.execSQL("CREATE TABLE IF NOT EXISTS store_orders(id INTEGER PRIMARY KEY AUTOINCREMENT,product TEXT,customer TEXT,phone TEXT,qty REAL,status TEXT,total REAL,created TEXT)");
            }
            if(o<4){
                if(!hasColumn(d,"store_orders","product_id"))d.execSQL("ALTER TABLE store_orders ADD COLUMN product_id INTEGER");
                if(!hasColumn(d,"transactions","order_id"))d.execSQL("ALTER TABLE transactions ADD COLUMN order_id INTEGER");
                if(!hasColumn(d,"transactions","product_id"))d.execSQL("ALTER TABLE transactions ADD COLUMN product_id INTEGER");
            }
            if(o<5){
                d.execSQL("CREATE TABLE IF NOT EXISTS invoices(id INTEGER PRIMARY KEY AUTOINCREMENT,customer TEXT,description TEXT,total REAL,paid REAL,status TEXT,created TEXT)");
                d.execSQL("CREATE TABLE IF NOT EXISTS payments(id INTEGER PRIMARY KEY AUTOINCREMENT,invoice_id INTEGER,amount REAL,created TEXT)");
            }
            if(o<7)d.execSQL("CREATE TABLE IF NOT EXISTS customer_requests(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,phone TEXT,address TEXT,category TEXT,kind TEXT,details TEXT,visit TEXT,status TEXT DEFAULT 'جديد',created TEXT DEFAULT CURRENT_TIMESTAMP)");
        }
        private boolean hasColumn(SQLiteDatabase d,String table,String column){
            Cursor c=d.rawQuery("PRAGMA table_info("+table+")",null);
            try{while(c.moveToNext())if(column.equalsIgnoreCase(c.getString(1)))return true;return false;}finally{c.close();}
        }
        void updateRequestStatus(int id,String status){ContentValues v=new ContentValues();v.put("status",status);getWritableDatabase().update("customer_requests",v,"id=?",new String[]{String.valueOf(id)});}
        void insert(String table,ContentValues v){getWritableDatabase().insert(table,null,v);}
        void addNetworkAsset(String n,String ip,String mac,String type,String channel,String location,String notes){ContentValues v=new ContentValues();v.put("name",n);v.put("ip",ip);v.put("mac",mac);v.put("type",type);v.put("channel",channel);v.put("location",location);v.put("notes",notes);insert("network_assets",v);}
        Cursor networkAssets(){return list("network_assets");}
        void deleteNetworkAsset(int id){getWritableDatabase().delete("network_assets","id=?",new String[]{String.valueOf(id)});}
        void addServicePrice(String service,String kind,double price,String unit,String notes){ContentValues v=new ContentValues();v.put("service",service);v.put("kind",kind);v.put("price",price);v.put("unit",unit);v.put("notes",notes);insert("service_prices",v);}
        Cursor servicePrices(){return list("service_prices");}
        void deleteServicePrice(int id){getWritableDatabase().delete("service_prices","id=?",new String[]{String.valueOf(id)});}
        void addCustomer(String n,String p,String a){ContentValues v=new ContentValues();v.put("name",n);v.put("phone",p);v.put("address",a);insert("customers",v);}
        void addSubscription(String customer,String plan,String speed,String start,String end,double price){ContentValues v=new ContentValues();v.put("customer",customer);v.put("plan",plan);v.put("speed",speed);v.put("start_at",start);v.put("end_at",end);v.put("price",price);v.put("status","نشط");insert("subscriptions",v);}
        void addJob(String t,String c,String tech,String visit,String status,double cost){ContentValues v=new ContentValues();v.put("title",t);v.put("customer",c);v.put("technician",tech);v.put("visit",visit);v.put("status",status);v.put("cost",cost);insert("jobs",v);}
        void addAppointment(String t,String w,String n){ContentValues v=new ContentValues();v.put("title",t);v.put("when_at",w);v.put("notes",n);insert("appointments",v);}
        void addTechnician(String n,String p,String s){ContentValues v=new ContentValues();v.put("name",n);v.put("phone",p);v.put("specialty",s);insert("technicians",v);}
        void addInventory(String n,double q,double p){ContentValues v=new ContentValues();v.put("name",n);v.put("qty",q);v.put("price",p);insert("inventory",v);}
        void addProduct(String n,String cat,String sku,double price,double qty,String details){ContentValues v=new ContentValues();v.put("name",n);v.put("category",cat);v.put("sku",sku);v.put("price",price);v.put("qty",qty);v.put("details",details);insert("products",v);}
        boolean addStoreOrder(String product,String customer,String phone,double qty,String status){
            if(product.trim().isEmpty() || qty<=0){toast("حدد المنتج واكتب كمية صحيحة");return false;}
            SQLiteDatabase d=getWritableDatabase();
            Cursor p=d.rawQuery("SELECT id,price,qty FROM products WHERE name=? COLLATE NOCASE ORDER BY id DESC LIMIT 1",new String[]{product.trim()});
            if(!p.moveToFirst()){p.close();toast("المنتج غير موجود في المتجر؛ أضفه أولاً");return false;}
            int productId=p.getInt(0);double price=p.getDouble(1),available=p.getDouble(2);p.close();
            if(available<qty){toast("الكمية المطلوبة أكبر من المخزون المتاح: "+available);return false;}
            double total=price*qty;
            d.beginTransaction();
            try{
                ContentValues order=new ContentValues();order.put("product_id",productId);order.put("product",product);order.put("customer",customer);order.put("phone",phone);order.put("qty",qty);order.put("status",status);order.put("total",total);order.put("created",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));
                long orderId=d.insertOrThrow("store_orders",null,order);
                ContentValues stock=new ContentValues();stock.put("qty",available-qty);
                d.update("products",stock,"id=?",new String[]{String.valueOf(productId)});
                ContentValues sale=new ContentValues();sale.put("title","بيع متجر: "+product+" — طلب رقم "+orderId);sale.put("amount",total);sale.put("kind","دخل");sale.put("created",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));
                sale.put("order_id",orderId);sale.put("product_id",productId);d.insertOrThrow("transactions",null,sale);
                d.setTransactionSuccessful();
            }catch(Exception ex){toast("تعذر حفظ الطلب دون تغيير المخزون");return false;}
            finally{d.endTransaction();}
            toast("تم تسجيل الطلب وخصم المخزون وإضافة الإيراد: "+total+" ج.م");
            return true;
        }
        boolean addInvoice(String customer,String description,double total,double paid){
            if(customer.trim().isEmpty()||description.trim().isEmpty()||total<=0||paid<0||paid>total){toast("راجع بيانات الفاتورة والمبلغ المدفوع");return false;}
            SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{String status=paid>=total?"مدفوعة":paid>0?"مدفوعة جزئيًا":"غير مدفوعة";ContentValues v=new ContentValues();v.put("customer",customer);v.put("description",description);v.put("total",total);v.put("paid",paid);v.put("status",status);v.put("created",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));long id=d.insertOrThrow("invoices",null,v);if(paid>0){ContentValues p=new ContentValues();p.put("invoice_id",id);p.put("amount",paid);p.put("created",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));d.insertOrThrow("payments",null,p);ContentValues t=new ContentValues();t.put("title","تحصيل فاتورة رقم "+id+" — "+customer);t.put("amount",paid);t.put("kind","دخل");t.put("created",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));d.insertOrThrow("transactions",null,t);}d.setTransactionSuccessful();}catch(Exception ex){toast("تعذر حفظ الفاتورة");return false;}finally{d.endTransaction();}toast("تم حفظ الفاتورة");return true;
        }
        boolean addPayment(int invoiceId,double amount){if(amount<=0){toast("اكتب مبلغًا صحيحًا");return false;}SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{Cursor c=d.rawQuery("SELECT customer,total,paid,status FROM invoices WHERE id=?",new String[]{String.valueOf(invoiceId)});if(!c.moveToFirst()){c.close();toast("الفاتورة غير موجودة");return false;}String customer=c.getString(0);double total=c.getDouble(1),paid=c.getDouble(2);c.close();double remaining=total-paid;if(amount>remaining+0.0001){toast("المبلغ أكبر من المتبقي: "+remaining+" ج.م");return false;}double next=paid+amount;ContentValues inv=new ContentValues();inv.put("paid",next);inv.put("status",next>=total?"مدفوعة":"مدفوعة جزئيًا");d.update("invoices",inv,"id=?",new String[]{String.valueOf(invoiceId)});ContentValues p=new ContentValues();p.put("invoice_id",invoiceId);p.put("amount",amount);p.put("created",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));d.insertOrThrow("payments",null,p);ContentValues t=new ContentValues();t.put("title","تحصيل فاتورة رقم "+invoiceId+" — "+customer);t.put("amount",amount);t.put("kind","دخل");t.put("created",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));d.insertOrThrow("transactions",null,t);d.setTransactionSuccessful();}catch(Exception ex){toast("تعذر تسجيل الدفعة");return false;}finally{d.endTransaction();}toast("تم تسجيل الدفعة وتحديث المتبقي");return true;}
        void addTransaction(String t,double a,String k){ContentValues v=new ContentValues();v.put("title",t);v.put("amount",a);v.put("kind",k);v.put("created",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));insert("transactions",v);}
        Cursor list(String t){return getReadableDatabase().rawQuery("SELECT * FROM "+t+" ORDER BY id DESC",null);}
        Cursor get(String t,int id){return getReadableDatabase().rawQuery("SELECT * FROM "+t+" WHERE id=?",new String[]{String.valueOf(id)});}
        void updateRecord(String key,int id,String[] cols,EditText[] fields){
            String t=key.equals("customers")?"customers":key.equals("subscriptions")?"subscriptions":key.equals("jobs")?"jobs":key.equals("appointments")?"appointments":key.equals("transactions")?"transactions":key.equals("inventory")?"inventory":key.equals("products")?"products":key.equals("store_orders")?"store_orders":"technicians";
            ContentValues v=new ContentValues();
            for(int i=0;i<cols.length;i++){String value=fields[i].getText().toString().trim();if(cols[i].equals("cost")||cols[i].equals("amount")||cols[i].equals("qty")||cols[i].equals("price"))v.put(cols[i],number(value));else v.put(cols[i],value);}
            getWritableDatabase().update(t,v,"id=?",new String[]{String.valueOf(id)});
        }
        Cursor searchList(String t,String q){
            String columns;
            switch(t){
                case "customer_requests": columns="name LIKE ? OR phone LIKE ? OR address LIKE ? OR category LIKE ? OR kind LIKE ? OR details LIKE ? OR status LIKE ?"; break;
                case "customers": columns="name LIKE ? OR phone LIKE ? OR address LIKE ?"; break;
                case "subscriptions": columns="customer LIKE ? OR plan LIKE ? OR speed LIKE ? OR status LIKE ?"; break;
                case "jobs": columns="title LIKE ? OR customer LIKE ? OR technician LIKE ? OR status LIKE ?"; break;
                case "appointments": columns="title LIKE ? OR when_at LIKE ? OR notes LIKE ?"; break;
                case "technicians": columns="name LIKE ? OR phone LIKE ? OR specialty LIKE ?"; break;
                case "inventory": columns="name LIKE ?"; break;
                case "products": columns="name LIKE ? OR category LIKE ? OR sku LIKE ? OR details LIKE ?"; break;
                case "store_orders": columns="product LIKE ? OR customer LIKE ? OR phone LIKE ? OR status LIKE ?"; break;
                case "invoices": columns="customer LIKE ? OR description LIKE ? OR status LIKE ?"; break;
                default: columns="title LIKE ? OR kind LIKE ? OR created LIKE ?";
            }
            if(q==null || q.trim().isEmpty()) return list(t);
            String[] parts=columns.split(" OR "); String[] args=new String[parts.length];
            for(int i=0;i<args.length;i++) args[i]="%"+q.trim()+"%";
            return getReadableDatabase().rawQuery("SELECT * FROM "+t+" WHERE "+columns+" ORDER BY id DESC",args);
        }
        int count(String t){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM "+t,null);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
        int sum(String t,String col,String where){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM("+col+"),0) FROM "+t+" WHERE "+where,null);c.moveToFirst();int n=(int)c.getDouble(0);c.close();return n;}
        void delete(String t,int id){
            SQLiteDatabase d=getWritableDatabase();
            if(!"store_orders".equals(t)){d.delete(t,"id=?",new String[]{String.valueOf(id)});return;}
            d.beginTransaction();
            try{
                Cursor order=d.rawQuery("SELECT product,qty,status,product_id FROM store_orders WHERE id=?",new String[]{String.valueOf(id)});
                if(!order.moveToFirst()){order.close();d.setTransactionSuccessful();return;}
                String product=order.getString(0);double qty=order.getDouble(1);String status=order.getString(2);
                int productId=order.isNull(3)?-1:order.getInt(3);order.close();
                if(!"ملغي".equals(status)){
                    if(productId>0){
                        d.execSQL("UPDATE products SET qty=qty+? WHERE id=?",new Object[]{qty,productId});
                    }else{
                        d.execSQL("UPDATE products SET qty=qty+? WHERE id=(SELECT id FROM products WHERE name=? COLLATE NOCASE ORDER BY id DESC LIMIT 1)",new Object[]{qty,product});
                    }
                    ContentValues cancelledSale=new ContentValues();cancelledSale.put("kind","ملغي");
                    int changed=d.update("transactions",cancelledSale,"order_id=?",new String[]{String.valueOf(id)});
                    if(changed==0){
                        d.execSQL("UPDATE transactions SET kind='ملغي' WHERE title LIKE ?",new Object[]{"%طلب رقم "+id+"%"});
                    }
                    ContentValues cancelled=new ContentValues();cancelled.put("status","ملغي");
                    d.update("store_orders",cancelled,"id=?",new String[]{String.valueOf(id)});
                }
                d.setTransactionSuccessful();
            }finally{d.endTransaction();}
        }
    }
}
