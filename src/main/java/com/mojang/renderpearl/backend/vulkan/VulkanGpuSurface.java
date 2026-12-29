package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import com.mojang.renderpearl.backend.api.GpuSurfaceBackend;
import java.util.Collection;
import java.util.List;

public class VulkanGpuSurface implements GpuSurfaceBackend {
    public VulkanGpuSurface(VulkanDevice device, long window) {}

    @Override
    public boolean isDXGI() {
        return false;
    }

    @Override
    public void configure(GpuSurface.Configuration configuration) {}

    @Override
    public boolean isSuboptimal() {
        return false;
    }

    @Override
    public void acquireNextTexture() {}

    @Override
    public void blitFromTexture(CommandEncoderBackend encoder, GpuTextureView texture) {}

    @Override
    public void present() {}

    @Override
    public Collection<GpuSurface.PresentMode> supportedPresentModes() {
        return List.of(GpuSurface.PresentMode.FIFO);
    }

    @Override
    public void close() {}
}
