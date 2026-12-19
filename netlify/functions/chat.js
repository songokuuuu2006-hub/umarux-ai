// قائمة الموديلات: كيجرب الأول، وإلا فشل كيدوز للموالي
const MODELS = (process.env.GEMINI_MODELS || 'gemini-2.5-flash,gemini-2.5-flash-lite')
  .split(',').map(m => m.trim()).filter(Boolean);

const json = (status, obj) =>
  new Response(JSON.stringify(obj), {
    status,
    headers: { 'Content-Type': 'application/json', 'Access-Control-Allow-Origin': '*' },
  });

const sleep = (ms) => new Promise(r => setTimeout(r, ms));

async function callGemini(model, apiKey, body) {
  const payload = { ...body };
  payload.generationConfig = {
    maxOutputTokens: 1024,
    ...(body.generationConfig || {}),
    // نطفيو "التفكير" باش الجواب يجي بسرعة (غير فـ 2.5)
    ...(model.includes('2.5') ? { thinkingConfig: { thinkingBudget: 0 } } : {}),
  };

  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), 8000); // ما نتسناوش بزاف
  try {
    const res = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${apiKey}`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
        signal: ctrl.signal,
      }
    );
    const data = await res.json().catch(() => ({}));
    return { status: res.status, data };
  } catch (e) {
    return { status: 504, data: { error: { message: 'timeout/network' } } };
  } finally {
    clearTimeout(timer);
  }
}

export default async (req) => {
  if (req.method === 'OPTIONS') return json(200, {});
  if (req.method !== 'POST') return json(405, { error: 'Method not allowed' });

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) return json(500, { error: 'GEMINI_API_KEY غير موجود فـ إعدادات Netlify' });

  let body;
  try { body = await req.json(); } catch { return json(400, { error: 'طلب غير صالح' }); }

  // كنقصو التاريخ: غير آخر 12 رسالة باش يبقى خفيف
  if (Array.isArray(body.contents) && body.contents.length > 12) {
    body.contents = body.contents.slice(-12);
  }

  let last = null;
  for (const model of MODELS) {
    let r = await callGemini(model, apiKey, body);
    if (r.status === 503) { await sleep(700); r = await callGemini(model, apiKey, body); }
    if (r.status === 200) return json(200, r.data);
    last = { model, ...r };
    // 400/403 = مشكل فـ المفتاح أو الطلب، ما غاديش يتصلح بتبديل الموديل
    if (r.status === 400 || r.status === 403) break;
  }

  const msg = last?.data?.error?.message || 'unknown';
  return json(last?.status || 500, {
    error: `[${last?.model}] ${last?.status}: ${msg}`.slice(0, 300),
  });
};
