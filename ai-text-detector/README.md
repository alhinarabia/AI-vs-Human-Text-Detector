# AI vs Human Text Detector (Java Desktop App)

Architecture:  Java Swing GUI  --HTTP-->  Python Flask server (your trained model)
                    |
                 SQLite database (history)

## One-time setup
1. Run your notebook fully. The last cell creates python_model/model/ai_human_model.joblib.
   (On Kaggle: download it from /kaggle/working/python_model/model/.)
2. Put ai_human_model.joblib into python_model/model/ of this project.
3. Install Python packages:   pip install -r python_model/requirements.txt
   IMPORTANT: your scikit-learn version should match the one used for training.
4. Install JDK 17+ and Maven.

## Run
1. Terminal 1:  start_server.bat  (Windows)  or  ./start_server.sh
2. Terminal 2:  cd java_app
                mvn compile exec:java -Dexec.mainClass=com.detector.Main
   Or build a jar:  mvn package   then   java -jar target/ai-text-detector-1.0.jar
   (run it from the java_app folder so detector.db is created there)
