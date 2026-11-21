Л.р. 4 — додаткові вікна (варіант 13 «Бібліотека»)

Скопіюйте з заміною (структура папок збігається з проєктом):
  app/src/main/java/com/example/library/  — 6 файлів .kt (Book.kt і SampleData.kt з Л.р. 3 не змінюються)
  app/src/main/res/layout/               — activity_main, activity_add_book, activity_book_details
  app/src/main/res/layout-land/          — activity_add_book (альбомна орієнтація)
  app/src/main/res/values/strings.xml    — замінити повністю

У AndroidManifest.xml всередину <application> (після <activity ... MainActivity>) додайте:

    <activity android:name=".AddBookActivity" android:exported="false" />
    <activity android:name=".BookDetailsActivity" android:exported="false" />
