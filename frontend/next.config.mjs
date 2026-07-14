/** @type {import('next').NextConfig} */
const nextConfig = {
  basePath: '/absports/3000',
  async rewrites() {
    return [
      {
        source: '/api/:path*',
        destination: 'http://localhost:8080/api/:path*',
      },
    ];
  },
};

export default nextConfig;
