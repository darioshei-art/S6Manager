/**
 * ===================== مدیریت بلوک S6 — بک‌اند (Apps Script Web App) =====================
 * این فایل رو داخل ادیتور Apps Script همون گوگل‌شیت (Extensions > Apps Script) جای‌گذاری کن.
 * فایل گوگل‌شیت: 1xKGHBcgidR3Shnps8mzK8iiZ13339N3sz7fBZaPP2OA
 *
 * بعد از پیست کردن:
 *  1) از منوی بالا تابع setupSheets رو یک‌بار دستی اجرا کن (برای ساخت شیت‌ها و ستون‌ها).
 *  2) Deploy > New deployment > نوع: Web app
 *     - Execute as: Me
 *     - Who has access: Anyone
 *     - دکمه‌ی Deploy رو بزن و لینک Web App رو کپی کن (چیزی شبیه
 *       https://script.google.com/macros/s/XXXXXXXX/exec)
 *  3) همون لینک رو بهم بده تا داخل اپ اندروید وصلش کنم (BASE_URL).
 *  4) API_KEY زیر رو به هر مقدار دلخواه عوض کن و همون مقدار رو بهم بگو.
 * ============================================================================
 */

const API_KEY = 'S6-CHANGE-THIS-KEY-1404'; // فقط با همین کلید، اپ اجازه‌ی خوندن/نوشتن داره

const SHEET_UNITS = 'Units';
const SHEET_TX = 'Transactions';
const SHEET_BALANCE = 'Balance';
const SHEET_PLANS = 'FuturePlans';

function ss_() {
  return SpreadsheetApp.openById('1xKGHBcgidR3Shnps8mzK8iiZ13339N3sz7fBZaPP2OA');
}

function setupSheets() {
  const ss = ss_();

  const units = ss.getSheetByName(SHEET_UNITS) || ss.insertSheet(SHEET_UNITS);
  if (units.getLastRow() === 0) {
    units.appendRow(['UnitNumber', 'OwnerName', 'OwnerPhone', 'TenantName', 'TenantPhone', 'HasTenant', 'Charge']);
  }

  const tx = ss.getSheetByName(SHEET_TX) || ss.insertSheet(SHEET_TX);
  if (tx.getLastRow() === 0) {
    tx.appendRow(['ID', 'DateISO', 'UnitNumber', 'PayerType', 'Type', 'Amount', 'Description', 'Status']);
  }

  const balance = ss.getSheetByName(SHEET_BALANCE) || ss.insertSheet(SHEET_BALANCE);
  if (balance.getLastRow() === 0) {
    balance.appendRow(['CurrentBalance']);
    balance.appendRow([0]);
  }

  const plans = ss.getSheetByName(SHEET_PLANS) || ss.insertSheet(SHEET_PLANS);
  if (plans.getLastRow() === 0) {
    plans.appendRow(['ID', 'Title', 'Amount', 'DateISO', 'Description']);
  }
}

// ---------------------------------------------------------------------------
// Entry points
// ---------------------------------------------------------------------------

function doGet(e) {
  try {
    checkAuth_(e);
    const action = e.parameter.action;
    let result;
    switch (action) {
      case 'getUnits': result = getUnits_(); break;
      case 'getBalance': result = getBalance_(); break;
      case 'getReport': result = getReport_(e.parameter); break;
      case 'getFuturePlans': result = getFuturePlans_(); break;
      default: return jsonError_('نامشخص: action نامعتبر است');
    }
    return jsonOk_(result);
  } catch (err) {
    return jsonError_(err.message);
  }
}

function doPost(e) {
  try {
    const body = JSON.parse(e.postData.contents);
    checkAuthBody_(body);
    const action = body.action;
    let result;
    switch (action) {
      case 'addOrUpdateUnit': result = addOrUpdateUnit_(body.unit); break;
      case 'deleteUnit': result = deleteUnit_(body.unitNumber); break;
      case 'addTransaction': result = addTransaction_(body.tx); break;
      case 'markDebtPaid': result = markDebtPaid_(body.id); break;
      case 'groupCharge': result = groupCharge_(body); break;
      case 'syncBalance': result = syncBalance_(body.newBalance); break;
      case 'addFuturePlan': result = addFuturePlan_(body.plan); break;
      case 'deleteFuturePlan': result = deleteFuturePlan_(body.id); break;
      default: return jsonError_('نامشخص: action نامعتبر است');
    }
    return jsonOk_(result);
  } catch (err) {
    return jsonError_(err.message);
  }
}

function checkAuth_(e) {
  if (!e.parameter.apiKey || e.parameter.apiKey !== API_KEY) {
    throw new Error('کلید API نامعتبر است');
  }
}
function checkAuthBody_(body) {
  if (!body.apiKey || body.apiKey !== API_KEY) {
    throw new Error('کلید API نامعتبر است');
  }
}

function jsonOk_(data) {
  return ContentService.createTextOutput(JSON.stringify({ ok: true, data: data }))
    .setMimeType(ContentService.MimeType.JSON);
}
function jsonError_(msg) {
  return ContentService.createTextOutput(JSON.stringify({ ok: false, error: msg }))
    .setMimeType(ContentService.MimeType.JSON);
}

// ---------------------------------------------------------------------------
// Units
// ---------------------------------------------------------------------------

function getUnits_() {
  const sheet = ss_().getSheetByName(SHEET_UNITS);
  const values = sheet.getDataRange().getValues();
  const rows = values.slice(1);
  return rows.map(r => ({
    unitNumber: r[0], ownerName: r[1], ownerPhone: r[2],
    tenantName: r[3], tenantPhone: r[4], hasTenant: r[5] === true || r[5] === 'TRUE',
    charge: Number(r[6]) || 0
  })).filter(u => u.unitNumber !== '');
}

function addOrUpdateUnit_(unit) {
  const sheet = ss_().getSheetByName(SHEET_UNITS);
  const values = sheet.getDataRange().getValues();
  for (let i = 1; i < values.length; i++) {
    if (String(values[i][0]) === String(unit.unitNumber)) {
      sheet.getRange(i + 1, 1, 1, 7).setValues([[
        unit.unitNumber, unit.ownerName, unit.ownerPhone,
        unit.tenantName, unit.tenantPhone, unit.hasTenant, unit.charge
      ]]);
      return { updated: true };
    }
  }
  sheet.appendRow([
    unit.unitNumber, unit.ownerName, unit.ownerPhone,
    unit.tenantName, unit.tenantPhone, unit.hasTenant, unit.charge
  ]);
  return { created: true };
}

function deleteUnit_(unitNumber) {
  const sheet = ss_().getSheetByName(SHEET_UNITS);
  const values = sheet.getDataRange().getValues();
  for (let i = 1; i < values.length; i++) {
    if (String(values[i][0]) === String(unitNumber)) {
      sheet.deleteRow(i + 1);
      return { deleted: true };
    }
  }
  return { deleted: false };
}

// ---------------------------------------------------------------------------
// Transactions (Debt / Deposit / Repair)
// ---------------------------------------------------------------------------

function addTransaction_(tx) {
  const sheet = ss_().getSheetByName(SHEET_TX);
  const id = Utilities.getUuid();
  const status = tx.type === 'Debt' ? 'Pending' : 'Paid';
  sheet.appendRow([
    id, tx.dateISO, tx.unitNumber, tx.payerType, tx.type, tx.amount, tx.description || '', status
  ]);

  // Deposits and repairs affect the fund balance immediately.
  // Debts do NOT affect balance until marked paid (see markDebtPaid_).
  if (tx.type === 'Deposit') {
    adjustBalance_(tx.amount);
  } else if (tx.type === 'Repair') {
    adjustBalance_(-tx.amount);
  }
  return { id: id };
}

function markDebtPaid_(id) {
  const sheet = ss_().getSheetByName(SHEET_TX);
  const values = sheet.getDataRange().getValues();
  for (let i = 1; i < values.length; i++) {
    if (values[i][0] === id) {
      const type = values[i][4];
      const amount = Number(values[i][5]);
      const status = values[i][7];
      if (type === 'Debt' && status === 'Pending') {
        sheet.getRange(i + 1, 8).setValue('Paid'); // Status column
        adjustBalance_(amount); // paying off the debt deposits money into the fund
      }
      return { paid: true };
    }
  }
  return { paid: false };
}

// ---------------------------------------------------------------------------
// Group charge — TWO separate modes:
//
// Mode A ("perUnitCharge"): از همون مبلغ شارژی که برای هر واحد جداگانه در
// بخش «ثبت واحد‌ها» ثبت کردی استفاده می‌کنه — هر واحد مبلغ شارژ خودش رو می‌گیره.
//
// Mode B ("customAmount"): یک مبلغ دلخواه که خودت همون لحظه وارد می‌کنی، و
// این مبلغ به‌صورت یکسان برای همه‌ی واحدهای انتخاب‌شده ثبت می‌شه (صرف‌نظر از
// این‌که در بخش ثبت واحد‌ها چه شارژی براشون تعریف شده).
//
// در هر دو حالت، تشخیص «برای مالک یا مستاجر» خودکاره: اگه واحد مستاجر داشته
// باشه بدهی برای مستاجر ثبت می‌شه، وگرنه برای مالک.
// ---------------------------------------------------------------------------

function groupCharge_(body) {
  const units = getUnits_();
  const sheet = ss_().getSheetByName(SHEET_TX);
  const dateISO = body.dateISO || new Date().toISOString();
  const mode = body.mode || 'perUnitCharge'; // 'perUnitCharge' | 'customAmount'
  const customAmount = Number(body.customAmount) || 0;
  const description = mode === 'customAmount' ? 'شارژ گروهی (مبلغ دلخواه)' : 'شارژ گروهی (شارژ ثبت‌شده‌ی واحد)';
  const created = [];

  units.forEach(u => {
    const amount = mode === 'customAmount' ? customAmount : Number(u.charge) || 0;
    if (!amount || amount <= 0) return;
    const payerType = u.hasTenant ? 'Tenant' : 'Owner';
    const id = Utilities.getUuid();
    sheet.appendRow([
      id, dateISO, u.unitNumber, payerType, 'Debt', amount, description, 'Pending'
    ]);
    created.push(id);
  });

  return { createdCount: created.length, mode: mode };
}

// ---------------------------------------------------------------------------
// Balance
// ---------------------------------------------------------------------------

function getBalance_() {
  const sheet = ss_().getSheetByName(SHEET_BALANCE);
  const val = sheet.getRange(2, 1).getValue();
  return { balance: Number(val) || 0 };
}

function adjustBalance_(delta) {
  const sheet = ss_().getSheetByName(SHEET_BALANCE);
  const current = Number(sheet.getRange(2, 1).getValue()) || 0;
  sheet.getRange(2, 1).setValue(current + delta);
}

function syncBalance_(newBalance) {
  const sheet = ss_().getSheetByName(SHEET_BALANCE);
  sheet.getRange(2, 1).setValue(Number(newBalance) || 0);
  return { balance: Number(newBalance) || 0 };
}

// ---------------------------------------------------------------------------
// Reports — filter by unit / owner-or-tenant / type / free-text search
// ---------------------------------------------------------------------------

function getReport_(params) {
  const sheet = ss_().getSheetByName(SHEET_TX);
  const values = sheet.getDataRange().getValues();
  const rows = values.slice(1);

  let list = rows.map(r => ({
    id: r[0], dateISO: r[1], unitNumber: r[2], payerType: r[3],
    type: r[4], amount: Number(r[5]), description: r[6], status: r[7]
  })).filter(t => t.id !== '');

  if (params.unitNumber) {
    list = list.filter(t => String(t.unitNumber) === String(params.unitNumber));
  }
  if (params.payerType) { // Owner | Tenant
    list = list.filter(t => t.payerType === params.payerType);
  }
  if (params.type) { // Debt | Deposit | Repair
    list = list.filter(t => t.type === params.type);
  }
  if (params.search) {
    const q = params.search.toString().toLowerCase();
    list = list.filter(t =>
      String(t.unitNumber).toLowerCase().includes(q) ||
      String(t.description).toLowerCase().includes(q) ||
      String(t.payerType).toLowerCase().includes(q)
    );
  }
  if (params.dateFrom) {
    list = list.filter(t => t.dateISO >= params.dateFrom);
  }
  if (params.dateTo) {
    list = list.filter(t => t.dateISO <= params.dateTo);
  }

  list.sort((a, b) => (a.dateISO < b.dateISO ? 1 : -1));
  return list;
}

// ---------------------------------------------------------------------------
// Future plans — kept completely separate from Balance/Transactions/Reports
// ---------------------------------------------------------------------------

function getFuturePlans_() {
  const sheet = ss_().getSheetByName(SHEET_PLANS);
  const values = sheet.getDataRange().getValues();
  return values.slice(1).map(r => ({
    id: r[0], title: r[1], amount: Number(r[2]), dateISO: r[3], description: r[4]
  })).filter(p => p.id !== '');
}

function addFuturePlan_(plan) {
  const sheet = ss_().getSheetByName(SHEET_PLANS);
  const id = Utilities.getUuid();
  sheet.appendRow([id, plan.title, plan.amount, plan.dateISO, plan.description || '']);
  return { id: id };
}

function deleteFuturePlan_(id) {
  const sheet = ss_().getSheetByName(SHEET_PLANS);
  const values = sheet.getDataRange().getValues();
  for (let i = 1; i < values.length; i++) {
    if (values[i][0] === id) {
      sheet.deleteRow(i + 1);
      return { deleted: true };
    }
  }
  return { deleted: false };
}
