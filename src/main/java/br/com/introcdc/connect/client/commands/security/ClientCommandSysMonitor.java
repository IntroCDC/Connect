package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.ConnectClient;
import br.com.introcdc.connect.client.command.ClientCommand;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HWDiskStore;
import oshi.util.FormatUtil;

import java.io.File;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class ClientCommandSysMonitor extends ClientCommand {

    private static ScheduledFuture<?> monitorTask;

    public ClientCommandSysMonitor() {
        super("sysmonitor", "monitor");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        if (input.equalsIgnoreCase("stop")) {
            if (monitorTask != null && !monitorTask.isCancelled()) {
                monitorTask.cancel(true);
                monitorTask = null;
                msg("> Monitor de sistema parado.");
            } else {
                msg("> Monitor de sistema não está rodando.");
            }
            return;
        }

        if (monitorTask != null && !monitorTask.isCancelled()) {
            msg("> Monitor já está rodando. Use 'sysmonitor stop' para parar.");
            return;
        }

        int interval = 5;
        int duration = 60;

        if (!input.isEmpty()) {
            String[] args = input.split(" ");
            if (args.length >= 1) interval = Integer.parseInt(args[0]);
            if (args.length >= 2) duration = Integer.parseInt(args[1]);
        }

        final int intervalFinal = Math.max(1, interval);
        final int durationFinal = Math.max(intervalFinal, duration);

        msg("> Iniciando monitor de sistema (intervalo: " + intervalFinal + "s, duração: " + durationFinal + "s)");
        msg("> Use 'sysmonitor stop' para parar antes.\n");

        SystemInfo si = new SystemInfo();
        CentralProcessor cpu = si.getHardware().getProcessor();
        final long[] prevTicks = cpu.getSystemCpuLoadTicks();

        monitorTask = ConnectClient.EXECUTOR.scheduleAtFixedRate(ConnectClient.runnable(() -> {
            try {
                CentralProcessor processor = si.getHardware().getProcessor();
                double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;
                System.arraycopy(processor.getSystemCpuLoadTicks(), 0, prevTicks, 0, prevTicks.length);

                GlobalMemory memory = si.getHardware().getMemory();
                long usedMem = memory.getTotal() - memory.getAvailable();
                double memPercent = (usedMem * 100.0) / memory.getTotal();

                long diskRead = 0, diskWrite = 0;
                for (HWDiskStore disk : si.getHardware().getDiskStores()) {
                    diskRead += disk.getReadBytes();
                    diskWrite += disk.getWriteBytes();
                }

                File root = File.listRoots()[0];
                long diskFree = root.getFreeSpace();
                long diskTotal = root.getTotalSpace();
                double diskPercent = ((diskTotal - diskFree) * 100.0) / diskTotal;

                StringBuilder sb = new StringBuilder();
                sb.append("[MONITOR] ");
                sb.append("CPU: ").append(String.format("%.1f%%", cpuLoad));
                sb.append(" | RAM: ").append(FormatUtil.formatBytes(usedMem))
                        .append("/").append(FormatUtil.formatBytes(memory.getTotal()))
                        .append(" (").append(String.format("%.1f%%", memPercent)).append(")");
                sb.append(" | Disco: ").append(String.format("%.1f%%", diskPercent));
                sb.append(" | Uptime: ").append(FormatUtil.formatElapsedSecs(si.getOperatingSystem().getSystemUptime()));

                msg(sb.toString());
            } catch (Exception e) {
                msg("[MONITOR] Erro: " + e.getMessage());
            }
        }), 0, intervalFinal, TimeUnit.SECONDS);

        ConnectClient.EXECUTOR.schedule(ConnectClient.runnable(() -> {
            if (monitorTask != null && !monitorTask.isCancelled()) {
                monitorTask.cancel(true);
                monitorTask = null;
                msg("> Monitor de sistema finalizado (duração atingida).");
            }
        }), durationFinal, TimeUnit.SECONDS);
    }
}
