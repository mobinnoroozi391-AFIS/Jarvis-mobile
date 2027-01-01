const page=document.getElementById('page');const chat=[];
const content={
chat:['گفتگوی هوشمند','رابط گفتگو آماده است. برای پاسخ واقعی، ابتدا یک ارائه‌دهنده هوش مصنوعی را در تنظیمات API متصل کن.'],
voice:['مرکز فرمان صوتی','طراحی رابط صوتی آماده است؛ دسترسی میکروفون و تبدیل گفتار هنوز به موتور صوتی متصل نشده است.'],
models:['مدیریت مدل‌های هوش مصنوعی','مدیریت مدل‌های ابری و محلی با قابلیت اولویت‌بندی و جایگزینی خودکار. اتصال مدل‌ها در نسخه بعدی فعال می‌شود.'],
devices:['دستگاه‌های متصل','پنل مدیریت چنددستگاهی برای موبایل، تبلت و رایانه. در حال حاضر هیچ دستگاهی جفت‌سازی نشده است.'],
memory:['حافظه هوشمند','ساختار حافظه کوتاه‌مدت و بلندمدت با همگام‌سازی رمزنگاری‌شده؛ هنوز به سرور حافظه متصل نیست.'],
settings:['تنظیمات سیستم','تنظیمات رابط کاربری، زبان، حریم خصوصی و اتصال‌دهنده‌ها.']
};
function showPage(id){const [title,desc]=content[id]||content.chat;let extra='';
if(id==='chat')extra='<div id="messages"><div class="bubble">سلام! من رابط JARVIS هستم. پس از اتصال API می‌توانم پاسخ هوشمند بدهم.</div></div><form class="chatbox" onsubmit="sendMessage(event)"><input id="prompt" placeholder="پیامت را برای جارویس بنویس..." autocomplete="off"><button>ارسال</button></form>';
if(id==='models')extra='<div class="page-grid"><div class="tile"><b>Cloud AI</b><span>اتصال API و اولویت‌بندی ارائه‌دهنده‌ها</span></div><div class="tile"><b>Local AI</b><span>مدل‌های نصب‌شده روی همین دستگاه</span></div><div class="tile"><b>Failover</b><span>جایگزینی خودکار در صورت خطا</span></div></div>';
if(id==='devices')extra='<div class="page-grid"><div class="tile"><b>Android</b><span>آماده جفت‌سازی</span></div><div class="tile"><b>Windows</b><span>آماده جفت‌سازی</span></div><div class="tile"><b>Tablet</b><span>آماده جفت‌سازی</span></div></div>';
if(id==='memory')extra='<div class="page-grid"><div class="tile"><b>حافظه کوتاه‌مدت</b><span>وضعیت: محلی / نمایشی</span></div><div class="tile"><b>حافظه بلندمدت</b><span>وضعیت: سرور متصل نیست</span></div><div class="tile"><b>رمزنگاری</b><span>نیازمند پیاده‌سازی و مدیریت کلید</span></div></div>';
if(id==='settings')extra='<div class="page-grid"><div class="tile"><b>زبان</b><span>فارسی / English</span></div><div class="tile"><b>ارائه‌دهندگان API</b><span>هنوز پیکربندی نشده</span></div><div class="tile"><b>حریم خصوصی</b><span>تنظیمات محلی رابط</span></div></div>';
if(id==='voice')extra='<div class="tile"><b>◉ میکروفون</b><span>رابط آماده؛ موتور صوتی هنوز متصل نیست.</span></div>';
page.innerHTML='<h2>'+title+'</h2><p>'+desc+'</p>'+extra+'<div class="notice">حالت نمایشی: این بخش فعلاً رابط کاربری است و قابلیت‌های سخت‌افزاری یا هوش مصنوعی تا زمان اتصال سرویس مربوطه فعال نیستند.</div>';
}
function sendMessage(e){e.preventDefault();const input=document.getElementById('prompt');const val=input.value.trim();if(!val)return;const messages=document.getElementById('messages');messages.insertAdjacentHTML('beforeend','<div class="bubble me"></div>');messages.lastElementChild.textContent=val;messages.insertAdjacentHTML('beforeend','<div class="bubble">برای دریافت پاسخ واقعی، یک کلید API معتبر در تنظیمات اتصال‌دهنده‌ها لازم است. در این نسخه هیچ پیامی به سرویس خارجی ارسال نمی‌شود.</div>');input.value='';}
showPage('chat');
if('serviceWorker'in navigator)window.addEventListener('load',()=>navigator.serviceWorker.register('./sw.js').catch(()=>{}));
