# diplom-zdachha
ПОЛНАЯ ИНСТРУКЦИЯ ПО ЗАПУСКУ ПРОЕКТА НА ДРУГОМ КОМПЬЮТЕРЕ
================================================================

ШАГ 1. Установите необходимое ПО
-------------------------------
Скачайте и установите:
- Java 17 (JDK): https://adoptium.net/ или https://www.oracle.com/java/technologies/downloads/
- Maven: https://maven.apache.org/download.cgi
- Git: https://git-scm.com/download/win


ШАГ 2. Скачайте проект с GitHub
-------------------------------
Откройте Git Bash или PowerShell и выполните:

git clone https://github.com/KRINCH1/diplom-zdachha.git
cd diplom-zdachha/project/backend


ШАГ 3. Настройте JAVA_HOME
--------------------------
В PowerShell выполните:
(Get-Command java).Source
$env:JAVA_HOME = "C:\Program Files\jdk-17.0.12"  # ЗАМЕНИТЕ НА ВАШ ПУТЬ

В Git Bash выполните:
which java
export JAVA_HOME="C:/Program Files/jdk-17.0.12"  # ЗАМЕНИТЕ НА ВАШ ПУТЬ


ШАГ 4. Запустите проект
-----------------------
mvn spring-boot:run


ШАГ 5. Откройте в браузере
--------------------------
http://localhost:8080


ВОЗМОЖНЫЕ ПРОБЛЕМЫ И РЕШЕНИЯ
----------------------------
1. "JAVA_HOME is not defined"
   -> Проверьте путь: echo %JAVA_HOME%
   -> Убедитесь, что путь правильный

2. "mvn not recognized"
   -> Maven не установлен или не добавлен в PATH
   -> Добавьте папку bin Maven в переменную PATH

3. Порт 8080 занят
   -> Запустите с другим портом:
   mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081

4. Ошибка с базой данных
   -> Проверьте, что папка data существует в папке backend


БЫСТРЫЙ ЗАПУСК (если JAVA_HOME уже настроен)
--------------------------------------------
Откройте PowerShell в папке проекта и выполните:
mvn spring-boot:run


УСТАНОВКА JAVA_HOME НАВСЕГДА (в PowerShell от имени администратора)
-------------------------------------------------------------------
[System.Environment]::SetEnvironmentVariable('JAVA_HOME', 'C:\Program Files\jdk-17.0.12', 'User')

После этого закройте и откройте терминал заново.


ПРОВЕРКА УСТАНОВКИ
------------------
java -version
mvn -version

Должны показать версии без ошибок.


ГОТОВО! Проект должен запуститься.
Если возникнет ошибка - скопируйте текст ошибки для диагностики.
================================================================
