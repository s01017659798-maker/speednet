(() => {
  'use strict';
  const $ = id => document.getElementById(id);
  const msg = text => { const el=$('routerMsg'); if(el) el.textContent=text; };
  const bridgeBase = () => {
    const raw=($('bridgeUrl')?.value||'').trim();
    if(!raw) throw new Error('أدخل عنوان خدمة الربط على الكمبيوتر أولاً.');
    let u; try { u=new URL(raw); } catch { throw new Error('عنوان خدمة الربط غير صحيح.'); }
    if(u.protocol!=='https:') throw new Error('يلزم عنوان HTTPS آمن لخدمة الربط. استخدم VPN أو HTTPS Reverse Proxy.');
    return u.origin;
  };
  const request = async (path) => {
    const base=bridgeBase(), token=($('bridgeToken')?.value||'').trim();
    if(!token) throw new Error('أدخل رمز الوصول للخدمة. لا تحفظه داخل التطبيق.');
    const router={
      host:($('routerHost')?.value||'').trim(),
      port:Number(($('routerPort')?.value||'').trim()),
      mode:$('routerMode')?.value||'auto',
      username:($('routerUser')?.value||'').trim(),
      password:$('routerPass')?.value||'',
      verify_tls:true
    };
    if(!router.host || !Number.isInteger(router.port) || router.port<1 || router.port>65535 || !router.username || !router.password)
      throw new Error('أكمل عنوان الراوتر والمنفذ واسم المستخدم وكلمة المرور.');
    const response=await fetch(base+path,{
      method:'POST',headers:{'Content-Type':'application/json','X-SpeedNet-Token':token},
      body:JSON.stringify({router})
    });
    let data={}; try{data=await response.json();}catch{}
    if(!response.ok) throw new Error(data.detail||('فشل طلب خدمة الربط: HTTP '+response.status));
    return data;
  };
  const showResources = data => {
    const rows=[
      ['الإصدار',data.version||'غير متاح'],
      ['الجهاز',data.board||'غير متاح'],
      ['مدة التشغيل',data.uptime||'غير متاح'],
      ['استهلاك المعالج',data.cpuLoad||'غير متاح'],
      ['الذاكرة الكلية',data.totalMemory||'غير متاح'],
      ['الذاكرة الحرة',data.freeMemory||'غير متاح']
    ];
    msg('تم الاتصال بنجاح عبر '+(data.mode||data.modeUsed||'Bridge')+'\n'+rows.map(x=>x[0]+': '+x[1]).join('\n')+'\nلم يتم تغيير إعدادات الراوتر.');
  };
  const nativeTest = () => {
    const host=$('routerHost').value.trim(),port=$('routerPort').value.trim(),user=$('routerUser').value.trim(),pass=$('routerPass').value;
    if(!host||!port||!user||!pass) throw new Error('أكمل عنوان الراوتر والمنفذ واسم المستخدم وكلمة المرور.');
    if(!window.AndroidBridge?.testMikroTik) throw new Error('أدخل عنوان خدمة الربط HTTPS لاختبار الراوتر من المتصفح.');
    const r=JSON.parse(window.AndroidBridge.testMikroTik(host,port,$('routerMode').value,user,pass));
    if(!r.ok) throw new Error(r.message||'تعذر الاتصال بالراوتر.');
    showResources(r);
  };
  const test=$('testRouter');
  if(test) test.onclick=async()=>{
    test.disabled=true; msg('جارٍ اختبار الاتصال...');
    try {
      if(($('bridgeUrl')?.value||'').trim()) showResources(await request('/api/router/test'));
      else nativeTest();
    } catch(e) { msg('فشل الاتصال: '+(e.message||'خطأ غير معروف')); }
    finally { test.disabled=false; if($('routerPass')) $('routerPass').value=''; }
  };
  const sync=$('syncRouter');
  if(sync) sync.onclick=async()=>{
    sync.disabled=true; msg('جارٍ قراءة حالة الراوتر...');
    try {
      const d=await request('/api/router/overview');
      const el=$('routerOverview'); if(!el) return;
      const count=k=>Array.isArray(d[k])?d[k].length:0;
      const items=[
        ['المشتركون PPP النشطون',count('pppActive')],
        ['جلسات Hotspot النشطة',count('hotspotActive')],
        ['واجهات الشبكة',count('interfaces')],
        ['Simple Queues',count('queues')]
      ];
      el.textContent='تمت قراءة البيانات بنجاح — '+(d.modeUsed||'Bridge')+'\n'+items.map(x=>x[0]+': '+x[1]).join(' | ')+
        (d.readErrors&&Object.keys(d.readErrors).length?'\nبعض القوائم لم تُقرأ بسبب الصلاحيات: '+Object.keys(d.readErrors).join('، '):'')+
        '\nهذه قراءة فقط؛ لم يتم تعديل إعدادات الراوتر.';
      msg('اكتملت قراءة حالة الراوتر.');
    } catch(e) { msg('تعذرت المزامنة: '+(e.message||'خطأ غير معروف')); }
    finally { sync.disabled=false; if($('routerPass')) $('routerPass').value=''; }
  };
})();
