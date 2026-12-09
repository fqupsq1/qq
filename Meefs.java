import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DefenderControl {

    // Запуск команды в PowerShell от имени администратора
    private static void runPowerShell(String command) {
        try {
            // Формируем вызов powershell с обходом политики выполнения
            String[] cmd = {
                    "powershell.exe",
                    "-NoProfile",
                    "-ExecutionPolicy", "Bypass",
                    "-Command",
                    command
            };

            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true); // объединяем stderr и stdout
            Process process = pb.start();

            // Читаем вывод
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("[PS] " + line);
            }

            int exitCode = process.waitFor();
            System.out.println("Команда завершена с кодом: " + exitCode);

        } catch (Exception e) {
            System.err.println("Ошибка выполнения: " + e.getMessage());
        }
    }

    // Запуск команды в CMD (для правки реестра)
    private static void runCmd(String command) {
        try {
            String[] cmd = {"cmd.exe", "/c", command};
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("[CMD] " + line);
            }
            process.waitFor();
        } catch (Exception e) {
            System.err.println("Ошибка выполнения: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Отключение Защитника Windows через Java ===");

        // Вариант 1: отключение защиты в реальном времени
        runPowerShell("Set-MpPreference -DisableRealtimeMonitoring $true");

        // Вариант 2: отключение службы WinDefend через реестр
        runCmd("reg add \"HKLM\\SYSTEM\\CurrentControlSet\\Services\\WinDefend\" " +
                "/v Start /t REG_DWORD /d 4 /f");

        System.out.println("Готово. Перезагрузите ПК для применения изменений.");
    }
}