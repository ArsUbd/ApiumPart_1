//java
        package com.eot.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/*
 Detailed inline comments added to explain each step of this helper class.
 Purpose:
  - Provide simple utilities to run shell/OS commands and collect their output.
  - Two primary approaches are shown:
      1) Runtime.exec(...) and reading the Process input stream directly
      2) ProcessBuilder configured to run a shell (useful for complex commands/piping)
 Notes:
  - This class is a small convenience wrapper and is synchronous/blocking.
  - Some methods assume a Unix-like shell (\"/bin/sh\"); on Windows the shell command differs
    (example: use \"cmd.exe /c\"), see comments near getBufferedReader for examples.
  - The implementation uses simple string concatenation for building the overall output; in
    production prefer StringBuilder to avoid repeated allocations.
*/

public class CommandPrompt {

    // Process instance for Runtime.exec(path) usage
    Process p;

    // ProcessBuilder instance available for future use (not reused across calls here)
    ProcessBuilder builder;

    /*
     runCommand
     - Uses Runtime.getRuntime().exec(command) to spawn a subprocess.
     - Reads the subprocess standard output line-by-line and accumulates it into a single string.
     - Stops early if a line contains both \"Console LogLevel: debug\" and \"Complete\" (example sentinel).
     - Example usage:
         CommandPrompt cp = new CommandPrompt();
         String output = cp.runCommand(\"ls -la\"); // on Unix-like OS
     - Throws IOException when process cannot be started.
     */
    public String runCommand(String command) throws
            IOException {
        // Start the process using Runtime.exec.
        // Note: Runtime.exec does not run commands through a shell, so shell features like globbing or piping
        // won't work unless you run the shell explicitly (e.g., \"/bin/sh -c <command>\").
        p = Runtime.getRuntime()
                .exec(command);

        // Wrap the process standard output stream for line-by-line reading
        BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));

        String line = "";
        String allLine = ""; // Accumulates all output; consider StringBuilder for large outputs
        int i = 1; // simple line counter (unused except for possible future debugging)

        // Read all available lines until EOF or the sentinel condition is met
        while((line = r.readLine()) != null) {
            // Append the line and a newline character to preserve original formatting
            allLine = allLine + "" + line + "\n";

            // Example of a sentinel check: break early if both substrings present in the same line.
            // This is an example tailored to some logs that print \"Console LogLevel: debug ... Complete\"
            if(line.contains("Console LogLevel: debug") && line.contains("Complete")) {
                break;
            }
            i++;
        }

        // Note: this method does not waitFor() the process to finish; if you need exit code or want to
        // avoid orphaned processes, call p.waitFor() and handle InterruptedException accordingly.
        return allLine;
    }

    /*
     getBufferedReader
     - Builds a ProcessBuilder that launches a shell and executes the provided command.
     - Returns a BufferedReader wrapped around the subprocess standard output stream.
     - This approach is useful when you need shell features like redirection, pipes, globbing, or environment expansions.
     - Important platform note:
         * On Unix-like systems use: \"/bin/sh\", \"-c\", \"<command>\" (current implementation).
         * On Windows use: \"cmd.exe\", \"/c\", \"<command>\" instead.
       Example (Unix):
         BufferedReader br = getBufferedReader(\"ls -la | grep src\");
       Example (Windows):
         Modify this method or detect OS and use \"cmd.exe /c\" for compatibility.
     - Throws IOException when process cannot be started.
    */
    public BufferedReader getBufferedReader(String command) throws
            IOException {
        List<String> commands = new ArrayList<>();

        // NOTE: the following uses /bin/sh which is available on Unix-like systems (Linux, macOS).
        // On Windows you must use cmd.exe /c or PowerShell. See platform detection example below.
        commands.add("/bin/sh");
        commands.add("-c");
        commands.add(command);

        // If you want cross-platform behavior, uncomment and adapt this example:
        // String os = System.getProperty(\"os.name\").toLowerCase();
        // if (os.contains(\"win\")) {
        //     commands.clear();
        //     commands.add(\"cmd.exe\");
        //     commands.add(\"/c\");
        //     commands.add(command);
        // }

        // Construct ProcessBuilder with the command list that instructs the shell to execute the string command
        ProcessBuilder builder = new ProcessBuilder(commands);

        // Optionally modify the builder environment or directory:
        Map<String, String> environ = builder.environment();
        // Example: environ.put(\"MY_VAR\",\"value\"); // set environment variable for the child process

        // Start the process and obtain its input stream to read stdout
        final Process process = builder.start();
        InputStream is = process.getInputStream();
        InputStreamReader isr = new InputStreamReader(is);

        // Return a buffered reader that callers can use to read the process stdout line-by-line
        return new BufferedReader(isr);
    }

    /*
     runCommandThruProcess
     - Convenience wrapper that uses getBufferedReader(...) to execute a command through a shell
       and collect all stdout into a single string.
     - This method is suitable for commands that require shell facilities (pipes, redirections).
     - Example:
         CommandPrompt cp = new CommandPrompt();
         String output = cp.runCommandThruProcess(\"ps aux | grep java\"); // Unix example
     - Throws IOException if the process cannot be launched.
    */
    public String runCommandThruProcess(String command) throws
            IOException {
        // Obtain buffered reader for the command executed via shell
        BufferedReader br = getBufferedReader(command);

        String line;
        String allLine = ""; // Accumulate output; for large outputs prefer StringBuilder

        // Read until EOF and append each line with a newline
        while((line = br.readLine()) != null) {
            allLine = allLine + "" + line + "\n";
        }

        // Note: again, the underlying process is not explicitly waited on or destroyed here.
        // If you need the exit code use process.waitFor() in getBufferedReader or expose the Process.
        return allLine;
    }
}
