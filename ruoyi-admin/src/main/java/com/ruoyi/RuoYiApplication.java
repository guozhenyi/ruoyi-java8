package com.ruoyi;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

/**
 * 启动程序
 *
 * @author ruoyi
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class RuoYiApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        ConfigurableApplicationContext context = SpringApplication.run(RuoYiApplication.class, args);
        System.out.println("====== 项目启动成功 =====");
        printAccessUrls(context.getEnvironment());
    }

    /**
     * 打印类似 Vite 的访问地址输出
     */
    private static void printAccessUrls(Environment env)
    {
        String port = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "/");
        if (!contextPath.endsWith("/"))
        {
            contextPath += "/";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(System.lineSeparator());
        sb.append("  ->  Local:   http://localhost:").append(port).append(contextPath).append(System.lineSeparator());
        List<String> ips = getNetworkIps();
        if (ips.isEmpty())
        {
            sb.append("  ->  Network: unavailable").append(System.lineSeparator());
        }
        else
        {
            for (String ip : ips)
            {
                sb.append("  ->  Network: http://").append(ip).append(":").append(port).append(contextPath).append(System.lineSeparator());
            }
        }
        System.out.println(sb);
    }

    /**
     * 获取本机所有非回环的 IPv4 地址
     */
    private static List<String> getNetworkIps()
    {
        List<String> ips = new ArrayList<>();
        try
        {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements())
            {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual())
                {
                    continue;
                }
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements())
                {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress())
                    {
                        ips.add(addr.getHostAddress());
                    }
                }
            }
        }
        catch (Exception e)
        {
            // 忽略，获取不到网卡信息时不打印 Network 地址
        }
        return ips;
    }
}
