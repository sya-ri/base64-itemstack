/*
 * MIT License
 *
 * Copyright (c) 2022 sya-ri
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.s7a.base64;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

/** Converts Bukkit item stacks to and from Base64 using Bukkit object streams. */
public class Base64ItemStack {
    private Base64ItemStack() {
    }

    /**
     * Serializes an item stack, preserving an empty slot as {@code null}.
     *
     * @param item the item stack or {@code null} for an empty slot
     * @return the Base64 representation of the serialized value
     * @throws Base64ConvertException if the value cannot be serialized
     */
    public static @NotNull String encode(@Nullable ItemStack item) throws Base64ConvertException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {
            dataOutput.writeObject(item);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception exception) {
            throw new Base64ConvertException(exception);
        }
    }

    /**
     * Restores an item stack from trusted data produced by {@link #encode(ItemStack)}.
     * The server must be able to read the serialized item format.
     *
     * @param base64 the encoded value
     * @return the restored item stack or {@code null} for an empty slot
     * @throws Base64ConvertException if the data cannot be decoded or deserialized
     */
    public static @Nullable ItemStack decode(@NotNull String base64) throws Base64ConvertException {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(decodeBase64(base64));
             BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {
            return (ItemStack) dataInput.readObject();
        } catch (Exception exception) {
            throw new Base64ConvertException(exception);
        }
    }

    private static byte[] decodeBase64(String base64) {
        // The old decoder required padding. The JDK accepts unpadded input by default.
        if (base64.length() % 4 != 0) {
            throw new IllegalArgumentException("Invalid Base64 length");
        }
        return Base64.getDecoder().decode(base64);
    }
}
