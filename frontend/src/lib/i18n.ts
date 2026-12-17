import { useState, useEffect } from 'react'

type Lang = 'en' | 'hi'

const translations: Record<Lang, Record<string, string>> = {
  en: {
    'nav.quickExit': 'Quick Exit',
    'nav.howToUse': 'How to use this website',
    'portal.title': 'Sunwai',
    'portal.subtitle': 'Campus Anti-Ragging Complaint Platform, AITR',
    'portal.confidentialNote': 'Your complaint is confidential — not anonymous. The Anti-Ragging Committee can see your Scholar ID.',
    'portal.committee': 'Anti-Ragging Committee',
    'portal.committeeDesc': 'Committee member login',
    'portal.hod': 'HOD / Director',
    'portal.hodDesc': 'Head of Department login',
    'portal.admin': 'Admin',
    'portal.adminDesc': 'System administration',
    'portal.guest': 'File a Complaint',
    'portal.guestDesc': 'Students and witnesses — no account needed',
    'login.title': 'Sign in',
    'login.username': 'Username',
    'login.password': 'Password',
    'login.submit': 'Sign in',
    'login.invalidCredentials': 'Invalid credentials. Please try again.',
    'login.accountLocked': 'Account locked. Try again in 15 minutes.',
    'login.serverError': 'Could not reach the server. Please try later.',
    'login.capsLock': 'Caps Lock is on',
    'guest.fileComplaint': 'File your complaint',
    'guest.fileComplaintDesc': 'Report a ragging incident confidentially',
    'guest.reportWitness': 'Report as a witness',
    'guest.reportWitnessDesc': 'You witnessed something — report it here',
    'guest.trackCase': 'Track your case',
    'guest.trackCaseDesc': 'Check the status of your complaint',
    'guest.chamber': 'Secret Chamber',
    'guest.chamberDesc': 'Private communication with the Committee',
    'guest.support': 'Support and counselling',
    'guest.supportDesc': 'Talk to someone. You are not alone.',
    'wizard.step1': 'Category & Location',
    'wizard.step2': 'Incident Details',
    'wizard.step3': 'Evidence',
    'wizard.step4': 'Scholar ID',
    'wizard.step5': 'Consent & Submit',
    'wizard.draftWarning': 'Your data is not saved until you submit.',
    'howto.title': 'How to use this website',
    'howto.confidentialNote': 'Confidential means the Committee can see your identity. It does not mean anonymous.',
    'howto.codesWarning': 'Your Status Code and PIN cannot be recovered. Write them down immediately.',
    'common.loading': 'Loading…',
    'common.error': 'Something went wrong.',
    'common.back': 'Back',
    'common.next': 'Next',
    'common.submit': 'Submit',
    'common.cancel': 'Cancel',
    'common.close': 'Close',
  },
  hi: {
    'nav.quickExit': 'त्वरित बाहर',
    'nav.howToUse': 'इस वेबसाइट का उपयोग कैसे करें',
    'portal.title': 'सुनवाई',
    'portal.subtitle': 'कैंपस रैगिंग विरोधी शिकायत प्लेटफॉर्म, AITR',
    'portal.confidentialNote': 'आपकी शिकायत गोपनीय है — अनाम नहीं। समिति आपकी Scholar ID देख सकती है।',
    'portal.committee': 'रैगिंग विरोधी समिति',
    'portal.committeeDesc': 'समिति सदस्य लॉगिन',
    'portal.hod': 'HOD / निदेशक',
    'portal.hodDesc': 'विभागाध्यक्ष लॉगिन',
    'portal.admin': 'व्यवस्थापक',
    'portal.adminDesc': 'सिस्टम प्रबंधन',
    'portal.guest': 'शिकायत दर्ज करें',
    'portal.guestDesc': 'छात्र और गवाह — खाते की जरूरत नहीं',
    'login.title': 'साइन इन करें',
    'login.username': 'उपयोगकर्ता नाम',
    'login.password': 'पासवर्ड',
    'login.submit': 'साइन इन',
    'login.invalidCredentials': 'अमान्य क्रेडेंशियल। कृपया पुनः प्रयास करें।',
    'login.accountLocked': 'खाता लॉक है। 15 मिनट बाद पुनः प्रयास करें।',
    'login.serverError': 'सर्वर से संपर्क नहीं हो सका।',
    'login.capsLock': 'Caps Lock चालू है',
    'guest.fileComplaint': 'शिकायत दर्ज करें',
    'guest.fileComplaintDesc': 'रैगिंग की घटना गोपनीय रूप से रिपोर्ट करें',
    'guest.reportWitness': 'गवाह के रूप में रिपोर्ट करें',
    'guest.reportWitnessDesc': 'आपने कुछ देखा — यहाँ रिपोर्ट करें',
    'guest.trackCase': 'अपना मामला ट्रैक करें',
    'guest.trackCaseDesc': 'अपनी शिकायत की स्थिति जाँचें',
    'guest.chamber': 'गुप्त कक्ष',
    'guest.chamberDesc': 'समिति के साथ निजी संवाद',
    'guest.support': 'सहायता और परामर्श',
    'guest.supportDesc': 'किसी से बात करें। आप अकेले नहीं हैं।',
    'wizard.step1': 'श्रेणी और स्थान',
    'wizard.step2': 'घटना का विवरण',
    'wizard.step3': 'साक्ष्य',
    'wizard.step4': 'Scholar ID',
    'wizard.step5': 'सहमति और सबमिट',
    'wizard.draftWarning': 'सबमिट करने तक आपका डेटा सहेजा नहीं जाता।',
    'howto.title': 'इस वेबसाइट का उपयोग कैसे करें',
    'howto.confidentialNote': 'गोपनीय का मतलब है समिति आपकी पहचान देख सकती है। यह अनाम नहीं है।',
    'howto.codesWarning': 'आपका Status Code और PIN पुनर्प्राप्त नहीं किया जा सकता। इसे तुरंत लिख लें।',
    'common.loading': 'लोड हो रहा है…',
    'common.error': 'कुछ गलत हो गया।',
    'common.back': 'वापस',
    'common.next': 'अगला',
    'common.submit': 'सबमिट',
    'common.cancel': 'रद्द करें',
    'common.close': 'बंद करें',
  },
}

export function useLanguage() {
  const [lang, setLang] = useState<Lang>(() =>
    (localStorage.getItem('sunwai-lang') as Lang) || 'en'
  )

  useEffect(() => {
    localStorage.setItem('sunwai-lang', lang)
    document.documentElement.setAttribute('lang', lang)
  }, [lang])

  const toggleLang = () => setLang(l => l === 'en' ? 'hi' : 'en')
  const t = (key: string) => translations[lang][key] ?? key

  return { lang, toggleLang, t }
}
