# R3D40LPRUB

A custom Java loader and agent for the **burpsuite_pro_** application.

## Requirements & Compilation

### Requirements
* **JDK 9 or higher** is mandatory for compilation and execution. This is required to access the internal JDK classes (like `jdk.internal.org.objectweb.asm`) used for patching.

### Compilation
1.  Place `MainApplicationForm.java`, `AgentLoader.java`, and the compile script in the same directory.
2.  **On Windows:** Run `Build.bat`.
3.  **On Linux/macOS:** Make the script executable (`chmod +x Build.sh`) and run `./Build.sh`.

This process creates the final `R3D40LPRUB.jar`.

---

## Usage

Place the target `burpsuite` JAR (e.g., `burpsuite_pro_*.jar`) in the same directory as `R3D40LPRUB.jar` and run:

```bash
java -javaagent:R3D40LPRUB.jar -jar R3D40LPRUB.jar
```

---

## References
* https://bbs.kanxue.com/thread-273274.htm
* http://scz.617.cn:8/misc/201910151519.txt
