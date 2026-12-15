import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export type LangCode = 'en' | 'hi';

const TRANSLATIONS: Record<LangCode, Record<string, string>> = {
  en: {
    'app.title': 'RetailPOS Enterprise',
    'nav.storefront': 'Public Storefront',
    'nav.login': 'Staff Login',
    'nav.logout': 'Logout',
    'nav.dashboard': 'Dashboard',
    'public.heroTitle': 'Browse Live Store Catalog',
    'public.heroSub': 'Real-time product availability, pricing, and GST details across our retail stores.',
    'public.searchPlaceholder': 'Search products by name or category...',
    'public.inStock': 'In Stock',
    'public.outOfStock': 'Out of Stock',
    'login.title': 'Sign in to POS Workspace',
    'login.subtitle': 'Enter your staff credentials to access your shop dashboard',
    'login.username': 'Username',
    'login.password': 'Password',
    'login.submit': 'Sign In',
    'dash.todayRevenue': "Today's Revenue",
    'dash.todayInvoices': "Today's Invoices",
    'dash.totalRevenue': 'Total Revenue',
    'dash.totalProducts': 'Active Products',
    'dash.lowStock': 'Low Stock Alerts',
    'dash.topSelling': 'Top Selling Products',
    'pos.newBill': 'New POS Invoice',
    'pos.customerName': 'Customer Name (Optional)',
    'pos.customerPhone': 'Phone Number (Optional)',
    'pos.paymentMode': 'Payment Mode',
    'pos.checkout': 'Generate Invoice & Print PDF',
    // Dynamic Sidebar Menu Title Mappings
    'Dashboard': 'Dashboard',
    'Inventory': 'Inventory',
    'Product Catalog': 'Product Catalog',
    'Low Stock Alerts': 'Low Stock Alerts',
    'POS Billing': 'POS Billing',
    'New Invoice': 'New Invoice',
    'Invoice History': 'Invoice History',
    'Administration': 'Administration',
    'Roles & Permissions': 'Roles & Permissions',
    'Menu Management': 'Menu Management'
  },
  hi: {
    'app.title': 'रिटेल पीओएस (RetailPOS)',
    'nav.storefront': 'पब्लिक स्टोर',
    'nav.login': 'स्टाफ लॉगिन',
    'nav.logout': 'लॉगआउट',
    'nav.dashboard': 'डैशबोर्ड',
    'public.heroTitle': 'लाइव स्टोर कैटलॉग देखें',
    'public.heroSub': 'हमारे रिटेल स्टोर के उपलब्ध उत्पादों की ताज़ा कीमतें और जीएसटी विवरण।',
    'public.searchPlaceholder': 'उत्पाद का नाम या श्रेणी खोजें...',
    'public.inStock': 'उपलब्ध',
    'public.outOfStock': 'स्टॉक समाप्त',
    'login.title': 'पीओएस कार्यक्षेत्र में लॉगिन करें',
    'login.subtitle': 'अपनी दुकान के डैशबोर्ड के लिए यूज़रनेम और पासवर्ड दर्ज करें',
    'login.username': 'यूज़रनेम',
    'login.password': 'पासवर्ड',
    'login.submit': 'लॉगिन करें',
    'dash.todayRevenue': 'आज की बिक्री',
    'dash.todayInvoices': 'आज के बिल',
    'dash.totalRevenue': 'कुल राजस्व',
    'dash.totalProducts': 'कुल उत्पाद',
    'dash.lowStock': 'कम स्टॉक अलर्ट',
    'dash.topSelling': 'सर्वाधिक बिकने वाले उत्पाद',
    'pos.newBill': 'नया पीओएस बिल',
    'pos.customerName': 'ग्राहक का नाम (वैकल्पिक)',
    'pos.customerPhone': 'मोबाइल नंबर (वैकल्पिक)',
    'pos.paymentMode': 'भुगतान का माध्यम',
    'pos.checkout': 'बिल बनाएं और PDF डाउनलोड करें',
    // Dynamic Sidebar Menu Title Mappings (Translates DB menuTree automatically!)
    'Dashboard': 'डैशबोर्ड',
    'Inventory': 'इन्वेंटरी (स्टॉक)',
    'Product Catalog': 'उत्पाद सूची',
    'Low Stock Alerts': 'कम स्टॉक चेतावनी',
    'POS Billing': 'पीओएस बिलिंग',
    'New Invoice': 'नया बिल बनाएं',
    'Invoice History': 'बिल इतिहास',
    'Administration': 'प्रशासन',
    'Roles & Permissions': 'भूमिकाएं और अनुमतियां',
    'Menu Management': 'मेनू प्रबंधन'
  }
};

@Injectable({ providedIn: 'root' })
export class LanguageService {
  private readonly STORAGE_KEY = 'retailpos_lang';
  private langSubject = new BehaviorSubject<LangCode>(this.getInitialLang());
  lang$ = this.langSubject.asObservable();

  get currentLang(): LangCode {
    return this.langSubject.value;
  }

  toggleLanguage(): void {
    const next: LangCode = this.langSubject.value === 'en' ? 'hi' : 'en';
    this.setLanguage(next);
  }

  setLanguage(lang: LangCode): void {
    localStorage.setItem(this.STORAGE_KEY, lang);
    this.langSubject.next(lang);
    document.documentElement.lang = lang;
  }

  translate(key: string): string {
    return TRANSLATIONS[this.langSubject.value][key] ?? key;
  }

  private getInitialLang(): LangCode {
    const saved = localStorage.getItem(this.STORAGE_KEY) as LangCode | null;
    return saved === 'hi' ? 'hi' : 'en';
  }
}