import { resolve } from "node:path";
import { defineConfig, loadEnv } from "vite";
import { createVitePlugins } from "./build/plugins";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");

  return {
    base: env.VITE_BASE_URL,
    define: {
      global: "window",
    },
    plugins: createVitePlugins(env),
    resolve: {
      alias: { "@": resolve(__dirname, "src") },
    },
    server: {
      host: "0.0.0.0",
      port: 5174,
      strictPort: true,
      proxy: {
        "/api": {
          target: env.VITE_BASE_URL_SERVER,
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api/, ""),
        },
      },
    },
    build: { target: "esnext", reportCompressedSize: false },
    optimizeDeps: { include: ["echarts", "md-editor-v3", "quill"] },
    css: { preprocessorOptions: { scss: { api: "modern" } } },
  };
});
