package br.com.introcdc.connect.client.commands.info;
/*
 * Written by IntroCDC, Bruno Coêlho at 15/01/2025 - 16:07
 */

import br.com.introcdc.connect.client.command.ClientCommand;
import br.com.introcdc.connect.client.components.ClientControlComponents;
import br.com.introcdc.connect.client.components.ClientFileComponents;
import com.github.sarxos.webcam.Webcam;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import oshi.SystemInfo;
import oshi.hardware.*;
import oshi.software.os.OperatingSystem;
import oshi.util.FormatUtil;

import javax.swing.filechooser.FileSystemView;
import java.io.File;

public class ClientCommandInfo extends ClientCommand {

    public ClientCommandInfo() {
        super("info");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        msg(getPCInfo());
    }

    public String getPCInfo() {
        StringBuilder sb = new StringBuilder("> " + System.getProperty("user.name") + " - ");

        // 1. Sistema Operacional (básico - sem OSHI)
        sb.append(System.getProperty("os.name")).append(" ")
                .append(System.getProperty("os.version")).append(" (")
                .append(System.getProperty("os.arch")).append(")");
        sb.append("\nPasta atual: ").append(new File(ClientFileComponents.FOLDER).getAbsolutePath());

        // 2. SO detalhado via OSHI
        SystemInfo si = null;
        try {
            si = ClientControlComponents.getSystemInfo();
            OperatingSystem os = si.getOperatingSystem();
            sb.append("\nProcessos: ").append(os.getProcessCount()).append(" - Sessões: ").append(os.getSessions().size());
            sb.append("\nBoot: ").append(ClientFileComponents.toDate(os.getSystemBootTime() * 1000L)).append(" - ").append(ClientFileComponents.toTime(os.getSystemUptime()));
        } catch (Throwable t) {
            sb.append("\nProcessos: N/A (").append(t.getMessage()).append(")");
        }

        // 3. Processador
        String processorName;
        try {
            processorName = getProcessorName();
        } catch (Throwable t) {
            processorName = "Desconhecido";
        }
        sb.append("\nProcessador: ").append(processorName);
        try {
            if (si != null) {
                CentralProcessor cpu = si.getHardware().getProcessor();
                long[] oldTicks = cpu.getSystemCpuLoadTicks();
                try {
                    Thread.sleep(500);
                } catch (Exception ignored) {
                }
                double cpuUsage = cpu.getSystemCpuLoadBetweenTicks(oldTicks) * 100.0;
                sb.append(" (").append(String.format("%.2f", cpuUsage)).append("%) | ")
                        .append(cpu.getPhysicalProcessorCount()).append("/").append(cpu.getLogicalProcessorCount())
                        .append(" | ").append(FormatUtil.formatHertz(cpu.getMaxFreq()));
            }
        } catch (Throwable ignored) {
        }

        // 4. Memória física (OSHI)
        try {
            if (si != null) {
                GlobalMemory memory = si.getHardware().getMemory();
                java.util.List<PhysicalMemory> physicalMemories = memory.getPhysicalMemory();
                double ramUsagePercent = ((double) (memory.getTotal() - memory.getAvailable()) / memory.getTotal()) * 100.0;
                sb.append("\nMemória: ").append(FormatUtil.formatBytes(memory.getTotal() - memory.getAvailable()))
                        .append(" / ").append(FormatUtil.formatBytes(memory.getTotal()))
                        .append(" (").append(String.format("%.2f", ramUsagePercent)).append("%) (").append(physicalMemories.size()).append(")\n - ");
                for (PhysicalMemory physicalMemory : physicalMemories) {
                    sb.append(FormatUtil.formatBytes(physicalMemory.getCapacity())).append(" (").append(physicalMemory.getMemoryType()).append(") ");
                }
            }
        } catch (Throwable t) {
            sb.append("\nMemória: N/A (").append(t.getMessage()).append(")");
        }

        // 5. RAM da JVM (nunca falha)
        Runtime runtime = Runtime.getRuntime();
        sb.append("\nJVM RAM: ").append(FormatUtil.formatBytes(runtime.totalMemory() - runtime.freeMemory())).append("/").append(FormatUtil.formatBytes(runtime.totalMemory()))
                .append(" | ").append(FormatUtil.formatBytes(runtime.freeMemory())).append("/").append(FormatUtil.formatBytes(runtime.maxMemory()));

        sb.append("\nJava: ").append(System.getProperty("java.runtime.name")).append(" ")
                .append(System.getProperty("java.version")).append(" (").append(System.getProperty("java.vendor")).append(")");

        // 6. Monitores e Webcams
        try {
            int displays = 0;
            if (si != null) {
                displays = si.getHardware().getDisplays().size();
            }
            int webcamCount = 0;
            try {
                webcamCount = Webcam.getWebcams().size();
            } catch (Throwable ignored) {
            }
            sb.append("\n\nMonitores: ").append(displays).append(" - Webcams: ").append(webcamCount);
        } catch (Throwable t) {
            sb.append("\n\nMonitores/Webcams: N/A");
        }

        // 7. GPU
        try {
            if (si != null) {
                java.util.List<GraphicsCard> graphicsCards = si.getHardware().getGraphicsCards();
                sb.append("\nPlacas Gráficas: ").append(graphicsCards.size());
                for (GraphicsCard graphicsCard : graphicsCards) {
                    sb.append("\n ").append(graphicsCard.getVendor()).append(" ").append(graphicsCard.getName())
                            .append(" (").append(FormatUtil.formatBytes(graphicsCard.getVRam())).append(" VRAM)");
                }
            }
        } catch (Throwable t) {
            sb.append("\nPlacas Gráficas: N/A (").append(t.getMessage()).append(")");
        }

        // 8. Armazenamento
        try {
            File[] roots = File.listRoots();
            if (roots != null && roots.length > 0) {
                FileSystemView fsv = FileSystemView.getFileSystemView();
                sb.append("\n\nArmazenamentos: ");
                for (File root : roots) {
                    String displayName = fsv.getSystemDisplayName(root);
                    sb.append(displayName.isEmpty() ? root.getAbsolutePath() : displayName).append(" ");
                }
            }
        } catch (Throwable t) {
            sb.append("\n\nArmazenamentos: N/A");
        }

        // 9. Discos (OSHI)
        try {
            if (si != null) {
                java.util.List<HWDiskStore> diskStores = si.getHardware().getDiskStores();
                sb.append("\nDiscos: ").append(diskStores.size()).append(" discos");
                for (HWDiskStore disk : diskStores) {
                    sb.append("\n ").append(disk.getModel()).append(" / ").append(FormatUtil.formatBytes(disk.getSize()));
                }
            }
        } catch (Throwable t) {
            sb.append("\nDiscos: N/A (").append(t.getMessage()).append(")");
        }

        // 10. Audio e USB
        try {
            if (si != null) {
                sb.append("\n\nInterfaces de Audio: ").append(si.getHardware().getSoundCards().size());
                sb.append("\nInterfaces USB: ").append(si.getHardware().getUsbDevices(true).size())
                        .append("/").append(si.getHardware().getUsbDevices(false).size());
            }
        } catch (Throwable t) {
            sb.append("\n\nAudio/USB: N/A (").append(t.getMessage()).append(")");
        }

        return sb.toString();
    }


    public static String getProcessorName() {
        try {
            return Advapi32Util.registryGetStringValue(
                    WinReg.HKEY_LOCAL_MACHINE,
                    "HARDWARE\\DESCRIPTION\\System\\CentralProcessor\\0",
                    "ProcessorNameString"
            );
        } catch (Throwable t) {
            return System.getenv("PROCESSOR_IDENTIFIER") != null ? System.getenv("PROCESSOR_IDENTIFIER") : "Desconhecido";
        }
    }


}
