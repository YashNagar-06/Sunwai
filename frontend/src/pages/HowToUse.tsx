import { useNavigate } from 'react-router-dom'
import { useLanguage } from '../lib/i18n'
import { QuickExit } from '../components/ui/QuickExit'
import { TopBar } from '../components/layout/TopBar'

export default function HowToUse() {
  const navigate = useNavigate()
  const { t, lang } = useLanguage()

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-900 px-4 py-8">
      <TopBar />
      <QuickExit />
      <div className="max-w-2xl mx-auto">
        <button onClick={() => navigate('/guest')} className="text-sm text-indigo-600 dark:text-indigo-400 hover:underline mb-4 block">← Back</button>
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 mb-6">{t('howto.title')}</h1>

        <div className="space-y-6">
          <section className="bg-white dark:bg-slate-800 rounded-xl p-5 shadow-sm border border-slate-200 dark:border-slate-700">
            <h2 className="font-semibold text-slate-700 dark:text-slate-200 mb-2">{lang === 'en' ? 'How to file a complaint' : 'शिकायत कैसे दर्ज करें'}</h2>
            <ol className="text-sm text-slate-600 dark:text-slate-400 space-y-2 list-decimal list-inside">
              <li>{lang === 'en' ? 'Click "File your complaint" on the home screen.' : 'होम स्क्रीन पर "शिकायत दर्ज करें" पर क्लिक करें।'}</li>
              <li>{lang === 'en' ? 'Fill in all 5 steps. Your data is NOT saved until you submit.' : 'सभी 5 चरण भरें। सबमिट करने तक डेटा सहेजा नहीं जाता।'}</li>
              <li>{lang === 'en' ? 'At the end, hold the submit button for 2 seconds.' : 'अंत में, सबमिट बटन को 2 सेकंड के लिए दबाए रखें।'}</li>
              <li>{lang === 'en' ? 'You will see your Reference Number, Status Code, and PIN exactly once. Write them down immediately.' : 'आपको रेफरेंस नंबर, स्टेटस कोड, और PIN एक बार दिखाई देगा। इसे तुरंत लिख लें।'}</li>
            </ol>
          </section>

          <section className="bg-amber-50 dark:bg-amber-900/30 rounded-xl p-5 border border-amber-200 dark:border-amber-700">
            <h2 className="font-semibold text-amber-800 dark:text-amber-300 mb-2">
              {lang === 'en' ? '⚠️ Confidential — not anonymous' : '⚠️ गोपनीय — अनाम नहीं'}
            </h2>
            <p className="text-sm text-amber-700 dark:text-amber-400">{t('howto.confidentialNote')}</p>
          </section>

          <section className="bg-white dark:bg-slate-800 rounded-xl p-5 shadow-sm border border-slate-200 dark:border-slate-700">
            <h2 className="font-semibold text-slate-700 dark:text-slate-200 mb-2">
              {lang === 'en' ? '🔑 Status Code and PIN' : '🔑 स्टेटस कोड और PIN'}
            </h2>
            <p className="text-sm text-slate-600 dark:text-slate-400 mb-2">{t('howto.codesWarning')}</p>
            <ul className="text-sm text-slate-600 dark:text-slate-400 space-y-1 list-disc list-inside">
              <li>{lang === 'en' ? 'Status Code: used to track your case and enter the Secret Chamber.' : 'स्टेटस कोड: केस ट्रैक करने और सीक्रेट चैंबर में प्रवेश के लिए।'}</li>
              <li>{lang === 'en' ? 'PIN: used to enter the Secret Chamber (along with the Status Code).' : 'PIN: स्टेटस कोड के साथ सीक्रेट चैंबर में प्रवेश के लिए।'}</li>
              <li>{lang === 'en' ? 'Neither can be recovered. Store them safely.' : 'दोनों को पुनर्प्राप्त नहीं किया जा सकता। इन्हें सुरक्षित रखें।'}</li>
            </ul>
          </section>

          <section className="bg-white dark:bg-slate-800 rounded-xl p-5 shadow-sm border border-slate-200 dark:border-slate-700">
            <h2 className="font-semibold text-slate-700 dark:text-slate-200 mb-2">
              {lang === 'en' ? '🔒 What is the Secret Chamber?' : '🔒 सीक्रेट चैंबर क्या है?'}
            </h2>
            <p className="text-sm text-slate-600 dark:text-slate-400">
              {lang === 'en'
                ? 'A private, encrypted message thread between you and the Anti-Ragging Committee. Only the Committee can read it — not HOD or Admin.'
                : 'आप और रैगिंग विरोधी समिति के बीच एक निजी, एन्क्रिप्टेड संदेश धागा। केवल समिति इसे पढ़ सकती है — HOD या Admin नहीं।'}
            </p>
          </section>

          <section className="bg-green-50 dark:bg-green-900/30 rounded-xl p-5 border border-green-200 dark:border-green-700">
            <h2 className="font-semibold text-green-800 dark:text-green-300 mb-2">
              {lang === 'en' ? '💙 Support and counselling' : '💙 सहायता और परामर्श'}
            </h2>
            <p className="text-sm text-green-700 dark:text-green-400">
              {lang === 'en'
                ? 'If you need to talk to someone, please reach out to the Student Counsellor at AITR. You are not alone.'
                : 'यदि आपको किसी से बात करनी है, कृपया AITR के छात्र परामर्शदाता से संपर्क करें। आप अकेले नहीं हैं।'}
            </p>
            <p className="text-sm text-green-600 dark:text-green-500 mt-2 font-medium">
              {lang === 'en' ? '📞 Counsellor contact: (to be added by admin)' : '📞 परामर्शदाता संपर्क: (admin द्वारा जोड़ा जाएगा)'}
            </p>
          </section>
        </div>
      </div>
    </div>
  )
}
