// SageMaker Code Editor 用プロキシ（SAGEMAKER=1 で起動時のみ使用）
// SageMaker が /absports/3000/* をそのまま送ってくるので:
//   /api/* → Backend に直接転送（Cookie 維持のため）
//   その他 → Next.js basePath を前置して転送
import http from 'node:http';

const NEXT_PORT = 3001;
const BACKEND_PORT = 8080;
const LISTEN_PORT = 3000;
const SAGEMAKER_PREFIX = '/absports/3000';
const NEXT_BASE_PATH = '/codeeditor/default/absports/3000';

const server = http.createServer((req, res) => {
  const url = req.url;

  // Strip SageMaker prefix to get the relative path
  let relativePath = url;
  if (url.startsWith(SAGEMAKER_PREFIX)) {
    relativePath = url.slice(SAGEMAKER_PREFIX.length) || '/';
  }

  // /api/* requests go directly to Backend
  if (relativePath.startsWith('/api/')) {
    proxy(req, res, '127.0.0.1', BACKEND_PORT, relativePath);
  } else {
    // Other requests: prepend Next.js basePath
    const nextPath = NEXT_BASE_PATH + relativePath;
    proxy(req, res, '127.0.0.1', NEXT_PORT, nextPath);
  }
});

function proxy(req, res, host, port, path) {
  const options = {
    hostname: host,
    port: port,
    path: path,
    method: req.method,
    headers: { ...req.headers, host: `${host}:${port}` },
  };

  const proxyReq = http.request(options, (proxyRes) => {
    // Rewrite Set-Cookie path
    const setCookie = proxyRes.headers['set-cookie'];
    if (setCookie) {
      proxyRes.headers['set-cookie'] = setCookie.map(c =>
        c.replace(/Path=\/[^;]*/i, 'Path=/')
         .replace(/SameSite=Strict/i, 'SameSite=Lax')
      );
    }
    res.writeHead(proxyRes.statusCode, proxyRes.headers);
    proxyRes.pipe(res, { end: true });
  });

  proxyReq.on('error', (err) => {
    res.writeHead(502);
    res.end('Bad Gateway: ' + err.message);
  });

  req.pipe(proxyReq, { end: true });
}

server.listen(LISTEN_PORT, '0.0.0.0', () => {
  console.log(`Proxy :${LISTEN_PORT}`);
  console.log(`  SageMaker sends: ${SAGEMAKER_PREFIX}/*`);
  console.log(`  /api/* -> Backend :${BACKEND_PORT}`);
  console.log(`  other  -> Next.js :${NEXT_PORT} (prepend ${NEXT_BASE_PATH})`);
});
