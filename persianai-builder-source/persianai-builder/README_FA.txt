PersianAI Builder - Forge 1.20.1

ساخت jar با GitHub Actions:
1. همه فایل‌ها را در یک repository آپلود کن.
2. فایل .github/workflows/build.yml را بساز.
3. تب Actions را باز کن و منتظر بمان تا ساخت سبز شود.
4. از بخش Artifacts فایل persianai-builder-jar را دانلود کن.
5. فایل jar داخل آن را در پوشه mods پک بگذار.

دستورهای بازی:
!بساز خونه چوبی 8 در 8
!بساز قلعه سنگی 20 در 20
!بساز برج شیشه 5 در 25
!بساز پل سنگی 30
!بساز ریل برقی 50
!پاک کن 10 در 10 در 10

کنترل‌پنل (بعد از ورود به دنیا):
http://localhost:25566

هوش مصنوعی (اختیاری):
/aibuilder key YOUR_API_KEY
/aibuilder endpoint https://openrouter.ai/api/v1/chat/completions
/aibuilder model openai/gpt-4o-mini

Ollama (لوکال، رایگان):
/aibuilder key ollama
/aibuilder endpoint http://localhost:11434/v1/chat/completions
/aibuilder model qwen2.5-coder:7b
