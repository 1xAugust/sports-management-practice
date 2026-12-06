const { test } = require('node:test');
const assert = require('node:assert/strict');
const { loadConfig, getFromProvider } = require('../src/app');
const http = require('node:http');
test('Provider JSON and 404', async () => {
  const server = http.createServer((req,res) => {res.setHeader('Content-Type','application/json'); if(req.url === '/missing'){res.statusCode=404;res.end('{}');}else res.end('{"id":1}');});
  await new Promise(r => server.listen(0,'127.0.0.1',r));
  try {const config=loadConfig({TOURNAMENT_PROVIDER_URL:'http://127.0.0.1:'+server.address().port});
    assert.equal((await getFromProvider(config,'/ok','test',()=>{})).body.id,1);
    await assert.rejects(getFromProvider(config,'/missing','test',()=>{}),e=>e.status===404);
  } finally {server.closeAllConnections();server.close();}
});
