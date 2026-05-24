import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

export default defineConfig({
  plugins: [vue()],
  server: {
    host: "0.0.0.0",
    port: 5173,
    proxy: {
      "/trip": {
        target: "http://127.0.0.1:9000",
        changeOrigin: true,
      },
      "/export": {
        target: "http://127.0.0.1:9000",
        changeOrigin: true,
      },
      "/weather": {
        target: "http://127.0.0.1:9000",
        changeOrigin: true,
      },
    },
  },
});
