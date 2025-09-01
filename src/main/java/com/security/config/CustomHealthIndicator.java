package com.security.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;

@Component
public class CustomHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        try {
            // Get system information
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            
            // Calculate memory usage
            long totalMemory = memoryBean.getHeapMemoryUsage().getMax();
            long usedMemory = memoryBean.getHeapMemoryUsage().getUsed();
            double memoryUsagePercent = totalMemory > 0 ? (double) usedMemory / totalMemory * 100 : 0;
            
            // Check if memory usage is critical
            if (memoryUsagePercent > 90) {
                return Health.down()
                    .withDetail("error", "High memory usage detected")
                    .withDetail("memory.used", formatBytes(usedMemory))
                    .withDetail("memory.total", formatBytes(totalMemory))
                    .withDetail("memory.usage.percent", String.format("%.2f%%", memoryUsagePercent))
                    .withDetail("os.name", osBean.getName())
                    .withDetail("os.version", osBean.getVersion())
                    .withDetail("os.arch", osBean.getArch())
                    .withDetail("system.load.average", String.format("%.2f", osBean.getSystemLoadAverage()))
                    .build();
            }
            
            // Check if memory usage is warning level
            if (memoryUsagePercent > 75) {
                return Health.status("WARNING")
                    .withDetail("warning", "Memory usage is getting high")
                    .withDetail("memory.used", formatBytes(usedMemory))
                    .withDetail("memory.total", formatBytes(totalMemory))
                    .withDetail("memory.usage.percent", String.format("%.2f%%", memoryUsagePercent))
                    .withDetail("os.name", osBean.getName())
                    .withDetail("os.version", osBean.getVersion())
                    .withDetail("os.arch", osBean.getArch())
                    .withDetail("system.load.average", String.format("%.2f", osBean.getSystemLoadAverage()))
                    .build();
            }
            
            // System is healthy
            return Health.up()
                .withDetail("status", "DentiMap Backend is running smoothly")
                .withDetail("memory.used", formatBytes(usedMemory))
                .withDetail("memory.total", formatBytes(totalMemory))
                .withDetail("memory.usage.percent", String.format("%.2f%%", memoryUsagePercent))
                .withDetail("os.name", osBean.getName())
                .withDetail("os.version", osBean.getVersion())
                .withDetail("os.arch", osBean.getArch())
                .withDetail("system.load.average", String.format("%.2f", osBean.getSystemLoadAverage()))
                .withDetail("available.processors", osBean.getAvailableProcessors())
                .build();
                
        } catch (Exception e) {
            return Health.down()
                .withDetail("error", "Health check failed: " + e.getMessage())
                .build();
        }
    }
    
    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
}
