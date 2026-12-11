package com.speednet.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.content.Context;

public class ClientActivity extends Activity {
    private final int navy=Color.rgb(9,22,48), panel=Color.rgb(21,39,70), gold=Color.rgb(231,190,101), blue=Color.rgb(45,151,218);
    private LinearLayout body;
    private ClientDB db;
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(navy);getWindow().setNavigationBarColor(navy);db=new ClientDB(this);home();}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(14,10,14,10);return t;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(navy);b.setAllCaps(false);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));return b;}
    private EditText field(LinearLayout box,String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTextColor(Color.WHITE);e.setHintTextColor(0xFFB7C1D1);e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));box.addView(e);return e;}
    private void base(String title){ScrollView sc=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(16,16,16,26);root.setBackgroundColor(navy);root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);sc.addView(root);setContentView(sc);
        TextView brand=text("◈  SPEED NET",26,gold);brand.setTypeface(null,Typeface.BOLD);root.addView(brand);root.addView(text("خدماتك ومنتجاتك في مكان واحد",14,0xFFD5DCE8));root.addView(text(title,20,Color.WHITE));body=new LinearLayout(this);body.setOrientation(1);root.addView(body);}
    private void action(String label,Runnable r){Button b=button(label);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,7,0,7);body.addView(b,p);b.setOnClickListener(v->r.run());}
    private void card(String emoji,String title,String desc,Runnable click){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(14,14,14,14);c.setBackgroundColor(panel);TextView icon=text(emoji,28,gold);icon.setGravity(Gravity.CENTER);c.addView(icon);TextView h=text(title,18,Color.WHITE);h.setTypeface(null,Typeface.BOLD);c.addView(h);c.addView(text(desc,13,0xFFD5DCE8));Button b=button("فتح القسم");b.setOnClickListener(v->click.run());c.addView(b);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,8,0,8);body.addView(c,p);}
    private void home(){base("الرئيسية");card("📹","الكاميرات وأنظمة المراقبة","شراء كاميرات أو طلب تركيب وصيانة",()->service("كاميرات مراقبة"));card("📡","الدش والريسيفرات","تركيب وضبط إشارة وبلاغ أعطال",()->service("دش وريسيفرات"));card("📺","الشاشات","شراء شاشة أو تعليق وتركيب وصيانة",()->service("شاشات"));card("🌐","إكسسوارات الإنترنت والشبكات","راوترات وسويتشات وكابلات وملحقات",()->service("إنترنت وشبكات"));card("🛒","المتجر","الكاميرات والشاشات والريسيفرات ومستلزمات الشبكة والدش",()->shop());card("🧰","طلباتي وبلاغاتي","متابعة الطلبات المسجلة على هذا الهاتف",()->myRequests());card("☎️","التواصل مع الإدارة","يمكن إضافة رقم الهاتف الرسمي من إعدادات الإدارة بعد ربط النظام",()->info("التواصل","سيظهر رقم الإدارة وواتساب بعد إعداد بيانات النشاط."));}
    private void service(String category){base(category);action("طلب تركيب جديد",()->request(category,"تركيب"));action("الإبلاغ عن عطل / طلب صيانة",()->request(category,"صيانة"));action("استفسار عن السعر",()->request(category,"استفسار سعر"));action("رجوع للرئيسية",()->home());}
    private void request(String category,String kind){base("طلب "+kind+" — "+category);EditText name=field(body,"الاسم بالكامل");EditText phone=field(body,"رقم الهاتف");EditText address=field(body,"العنوان بالتفصيل");EditText details=field(body,"وصف المطلوب أو العطل");EditText visit=field(body,"موعد مناسب للزيارة (اختياري)");TextView note=text("السعر النهائي للتركيب أو الصيانة يحدده فريق الإدارة بعد مراجعة التفاصيل، ولن يتم تأكيد أي تكلفة قبل موافقتك.",13,gold);body.addView(note);action("إرسال الطلب",()->{if(name.getText().toString().trim().isEmpty()||phone.getText().toString().trim().isEmpty()||details.getText().toString().trim().isEmpty()){info("بيانات ناقصة","اكتب الاسم ورقم الهاتف ووصف الطلب.");return;}db.addRequest(name.getText().toString(),phone.getText().toString(),address.getText().toString(),category,kind,details.getText().toString(),visit.getText().toString());info("تم حفظ الطلب على هذا الهاتف","تم حفظ الطلب في قاعدة بيانات Speed Net المشتركة على هذا الجهاز، ويمكن للإدارة مراجعته من قسم طلبات العملاء.");home();});action("رجوع",()->service(category));}
    private void shop(){base("متجر Speed Net");String[] cats={"كاميرات مراقبة","شاشات","ريسيفرات","إكسسوارات الإنترنت","مستلزمات الدش","إكسسوارات الكاميرات"};String[] icons={"📹","📺","📡","🌐","🛰️","🔌"};for(int i=0;i<cats.length;i++){final String c=cats[i];card(icons[i],c,"تصفح المنتجات والصور والأسعار بعد تحميل كتالوج الإدارة",()->productRequest(c));}action("رجوع للرئيسية",()->home());}
    private void productRequest(String category){base("طلب شراء — "+category);EditText product=field(body,"اسم المنتج أو الموديل المطلوب");EditText qty=field(body,"الكمية");qty.setText("1");EditText name=field(body,"اسم العميل");EditText phone=field(body,"رقم الهاتف");EditText address=field(body,"العنوان / طريقة الاستلام");action("إرسال طلب شراء",()->{if(product.getText().toString().trim().isEmpty()||name.getText().toString().trim().isEmpty()||phone.getText().toString().trim().isEmpty()){info("بيانات ناقصة","اكتب المنتج والاسم ورقم الهاتف.");return;}db.addRequest(name.getText().toString(),phone.getText().toString(),address.getText().toString(),category,"شراء",product.getText().toString()+" — الكمية: "+qty.getText().toString(),"");info("تم حفظ طلب الشراء محليًا","تم حفظ طلب الشراء في قاعدة بيانات Speed Net المشتركة على هذا الجهاز.");home();});action("رجوع للمتجر",()->shop());}
    private void myRequests(){base("طلباتي وبلاغاتي");android.database.Cursor c=db.requests();if(c.getCount()==0)body.addView(text("لا توجد طلبات محفوظة على هذا الهاتف.",15,0xFFD5DCE8));while(c.moveToNext()){String s=c.getString(1)+" — "+c.getString(5)+"\n"+c.getString(4)+" • "+c.getString(6)+"\n"+c.getString(8);LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(10,10,10,10);card.setBackgroundColor(panel);card.addView(text(s,14,Color.WHITE));body.addView(card);}c.close();action("رجوع للرئيسية",()->home());}
    private void info(String title,String message){new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("حسنًا",null).show();}
    private class ClientDB extends SQLiteOpenHelper{
        ClientDB(Context c){super(c,"speednet.db",null,7);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE IF NOT EXISTS customer_requests(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,phone TEXT,address TEXT,category TEXT,kind TEXT,details TEXT,visit TEXT,status TEXT DEFAULT 'جديد',created TEXT DEFAULT CURRENT_TIMESTAMP)");}
        public void onUpgrade(SQLiteDatabase d,int oldVersion,int newVersion){d.execSQL("CREATE TABLE IF NOT EXISTS customer_requests(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,phone TEXT,address TEXT,category TEXT,kind TEXT,details TEXT,visit TEXT,status TEXT DEFAULT 'جديد',created TEXT DEFAULT CURRENT_TIMESTAMP)");}
        void addRequest(String name,String phone,String address,String category,String kind,String details,String visit){ContentValues v=new ContentValues();v.put("name",name);v.put("phone",phone);v.put("address",address);v.put("category",category);v.put("kind",kind);v.put("details",details);v.put("visit",visit);getWritableDatabase().insert("customer_requests",null,v);}
        android.database.Cursor requests(){return getReadableDatabase().rawQuery("SELECT * FROM customer_requests ORDER BY id DESC",null);}
    }
}
