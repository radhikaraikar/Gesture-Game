@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-24
set PATH=%JAVA_HOME%\bin;%PATH%
set M2=%USERPROFILE%\.m2\repository
set JFX=21.0.2
set CP=target\classes;%M2%\org\openjfx\javafx-controls\%JFX%\javafx-controls-%JFX%-win.jar;%M2%\org\openjfx\javafx-controls\%JFX%\javafx-controls-%JFX%.jar;%M2%\org\openjfx\javafx-base\%JFX%\javafx-base-%JFX%-win.jar;%M2%\org\openjfx\javafx-base\%JFX%\javafx-base-%JFX%.jar;%M2%\org\openjfx\javafx-graphics\%JFX%\javafx-graphics-%JFX%-win.jar;%M2%\org\openjfx\javafx-graphics\%JFX%\javafx-graphics-%JFX%.jar;%M2%\org\openjfx\javafx-fxml\%JFX%\javafx-fxml-%JFX%-win.jar;%M2%\org\openjfx\javafx-fxml\%JFX%\javafx-fxml-%JFX%.jar;%M2%\org\openjfx\javafx-media\%JFX%\javafx-media-%JFX%-win.jar;%M2%\org\openjfx\javafx-media\%JFX%\javafx-media-%JFX%.jar;%M2%\org\openjfx\javafx-swing\%JFX%\javafx-swing-%JFX%-win.jar;%M2%\org\openjfx\javafx-swing\%JFX%\javafx-swing-%JFX%.jar

java --module-path "%M2%\org\openjfx\javafx-controls\%JFX%;%M2%\org\openjfx\javafx-base\%JFX%;%M2%\org\openjfx\javafx-graphics\%JFX%;%M2%\org\openjfx\javafx-fxml\%JFX%;%M2%\org\openjfx\javafx-media\%JFX%;%M2%\org\openjfx\javafx-swing\%JFX%" --add-modules javafx.controls,javafx.fxml,javafx.media,javafx.swing --enable-native-access=javafx.graphics,javafx.media -cp "%CP%" com.gesturegame.App
pause
