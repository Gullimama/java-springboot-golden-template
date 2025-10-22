import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const TOKEN = __ENV.TOKEN || 'demo-token';

const errorRate = new Rate('errors');

export let options = {
  stages: [
    { duration: '2m', target: 10 }, // Ramp up to 10 users
    { duration: '5m', target: 10 }, // Stay at 10 users
    { duration: '2m', target: 20 }, // Ramp up to 20 users
    { duration: '5m', target: 20 }, // Stay at 20 users
    { duration: '2m', target: 0 }, // Ramp down to 0 users
  ],
  thresholds: {
    http_req_duration: ['p(95)<2000'], // 95% of requests must complete below 2s
    http_req_failed: ['rate<0.1'], // Error rate must be below 10%
    errors: ['rate<0.1'],
  },
};

const headers = {
  'Authorization': `Bearer ${TOKEN}`,
  'Content-Type': 'application/json',
};

export default function() {
  // Test Gateway Health
  let response = http.get(`${BASE_URL}/api/v1/gateway/health`);
  check(response, {
    'gateway health status is 200': (r) => r.status === 200,
  });
  errorRate.add(response.status !== 200);

  // Test Products API
  response = http.get(`${BASE_URL}/api/v1/products?page=0&size=10`, { headers });
  check(response, {
    'products status is 200': (r) => r.status === 200,
    'products response time < 1s': (r) => r.timings.duration < 1000,
  });
  errorRate.add(response.status !== 200);

  // Test Product Search
  response = http.get(`${BASE_URL}/api/v1/products/search?q=test&page=0&size=10`, { headers });
  check(response, {
    'product search status is 200': (r) => r.status === 200,
    'product search response time < 1s': (r) => r.timings.duration < 1000,
  });
  errorRate.add(response.status !== 200);

  // Test Orders API
  response = http.get(`${BASE_URL}/api/v1/orders?page=0&size=10`, { headers });
  check(response, {
    'orders status is 200': (r) => r.status === 200,
    'orders response time < 1s': (r) => r.timings.duration < 1000,
  });
  errorRate.add(response.status !== 200);

  // Test AI Chat
  const chatPayload = JSON.stringify({
    messages: [
      {
        role: 'user',
        content: 'Hello, can you help me find products?'
      }
    ]
  });
  
  response = http.post(`${BASE_URL}/api/v1/ai/chat`, chatPayload, { headers });
  check(response, {
    'AI chat status is 200': (r) => r.status === 200,
    'AI chat response time < 5s': (r) => r.timings.duration < 5000,
  });
  errorRate.add(response.status !== 200);

  // Test AI Embeddings
  const embeddingPayload = JSON.stringify({
    text: 'This is a test product for embedding generation'
  });
  
  response = http.post(`${BASE_URL}/api/v1/ai/embeddings`, embeddingPayload, { headers });
  check(response, {
    'AI embeddings status is 200': (r) => r.status === 200,
    'AI embeddings response time < 3s': (r) => r.timings.duration < 3000,
  });
  errorRate.add(response.status !== 200);

  // Test AI RAG Query
  const ragPayload = JSON.stringify({
    query: 'What products are available?'
  });
  
  response = http.post(`${BASE_URL}/api/v1/ai/rag/query`, ragPayload, { headers });
  check(response, {
    'AI RAG status is 200': (r) => r.status === 200,
    'AI RAG response time < 5s': (r) => r.timings.duration < 5000,
  });
  errorRate.add(response.status !== 200);

  // Test GraphQL
  const graphqlPayload = JSON.stringify({
    query: 'query { products { id sku name price } }'
  });
  
  response = http.post(`${BASE_URL}/graphql`, graphqlPayload, { headers });
  check(response, {
    'GraphQL status is 200': (r) => r.status === 200,
    'GraphQL response time < 2s': (r) => r.timings.duration < 2000,
  });
  errorRate.add(response.status !== 200);

  sleep(1);
}

export function handleSummary(data) {
  return {
    'summary.json': JSON.stringify(data, null, 2),
  };
}
