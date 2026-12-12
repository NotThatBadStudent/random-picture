# Генератор случайного рисунка

Курсовая работа по дисциплине «Разработка защищенных сетевых приложений». Java 17, Swing, Log4j 2, Gradle.

Сборка исполняемого jar (результат и копия settings.txt в `build/libs`): `./gradlew fatJar` (в Windows: `gradlew.bat fatJar`)

Генерация документации JavaDoc (результат в `build/docs/javadoc/index.html`): `./gradlew javadoc`

Запуск из каталога, где лежат jar и settings.txt: `cd build/libs`, затем `java -jar random-picture.jar`

Параметры рисунка задаются в settings.txt; после изменения файла нажмите «Считать настройки». Лог пишется в консоль и в `logs/app.log`.
