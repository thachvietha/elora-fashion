import { resolve } from "node:path";
import { defineConfig, loadEnv } from "vite";
import { createVitePlugins } from "./build/plugins";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, __dirname, "") as ImportMetaEnv;

  return {
    base: env.VITE_BASE_URL,
    plugins: createVitePlugins(env),
    define: {
      global: "globalThis",
    },
    resolve: {
      alias: {
        "@": resolve(__dirname, "src"),
      },
    },
    server: {
      host: "0.0.0.0",
      port: 9980,
      historyApiFallback: true,
      headers: {
        "Cache-Control": "no-store",
      },
      proxy: {
        // Chỉ public đường dẫn gateway; địa chỉ backend auth không xuất hiện trong mã frontend.
        "/auth-gateway/admin": {
          target: env.VITE_BASE_URL_SERVER || "http://localhost:8386",
          changeOrigin: true,
          secure: false,
          rewrite: path => path.replace(/^\/auth-gateway\/admin/, "/api/v1/auth"),
        },
        "/auth-gateway/customer": {
          target: env.VITE_BASE_URL_SERVER || "http://localhost:8386",
          changeOrigin: true,
          secure: false,
          rewrite: path => path.replace(/^\/auth-gateway\/customer/, "/api/customer/auth"),
        },
        // Proxy API requests đến backend
        "/api": {
          target: env.VITE_BASE_URL_SERVER || "http://localhost:8386",
          changeOrigin: true,
          secure: false,
        },
        // Proxy OAuth2 requests
        "/oauth2": {
          target: env.VITE_BASE_URL_SERVER || "http://localhost:8386",
          changeOrigin: true,
          secure: false,
        },
        // Proxy auth requests
        "/auth": {
          target: env.VITE_BASE_URL_SERVER || "http://localhost:8386",
          changeOrigin: true,
          secure: false,
        },
      },
    },
    build: {
      target: "esnext",
      reportCompressedSize: false,
    },
    optimizeDeps: {
      include: ["echarts", "md-editor-v3", "quill"],
    },
    css: {
      preprocessorOptions: {
        scss: {
          api: "modern",
        },
      },
    },
  };
});
