package com.ruoyi.common.utils;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * URL工具类
 *
 * @author ruoyi
 */
public class UrlUtils
{
    /**
     * URI中允许直接出现的字符，其余字符需要做百分号编码
     */
    private static final String SAFE_CHARS = "-_.!~*'()/:@&=+$,;?%#";

    /**
     * 十六进制字符表
     */
    private static final char[] HEX_CHARS = "0123456789ABCDEF".toCharArray();

    /**
     * 将字符串地址转换为URL对象
     * <p>
     * JDK 20起 new URL(String) 构造方法已被废弃，这里先按RFC 3986解析为URI再转换；
     * 地址中包含空格等非法的URI字符时，先做百分号编码再转换，保持与原构造方法一致的宽松行为。
     *
     * @param spec 地址
     * @return URL对象
     * @throws MalformedURLException 地址格式不正确时抛出
     */
    public static URL toURL(String spec) throws MalformedURLException
    {
        try
        {
            return new URI(spec).toURL();
        }
        catch (URISyntaxException | IllegalArgumentException e)
        {
            // 地址中包含空格等非法的URI字符，转义后重试
            try
            {
                return new URI(encode(spec)).toURL();
            }
            catch (URISyntaxException | IllegalArgumentException e1)
            {
                throw new MalformedURLException(spec + " : " + e1.getMessage());
            }
        }
    }

    /**
     * 对URI中的非法字符做百分号编码
     *
     * @param spec 地址
     * @return 编码后的地址
     */
    private static String encode(String spec)
    {
        StringBuilder sb = new StringBuilder(spec.length() + 16);
        for (int i = 0; i < spec.length(); i++)
        {
            char c = spec.charAt(i);
            if (c < 0x80 && (Character.isLetterOrDigit(c) || SAFE_CHARS.indexOf(c) >= 0))
            {
                sb.append(c);
            }
            else
            {
                // 按UTF-8编码后逐字节转成%XX
                for (byte b : String.valueOf(c).getBytes(StandardCharsets.UTF_8))
                {
                    sb.append('%').append(HEX_CHARS[(b >> 4) & 0x0F]).append(HEX_CHARS[b & 0x0F]);
                }
            }
        }
        return sb.toString();
    }
}
