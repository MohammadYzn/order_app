import { test, expect } from '@playwright/test';

test('valid order returns 201 with id, status and total', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: { customerId: 'C', quantity: 2, unitPrice: 30 },
  });

  expect(response.status()).toBe(201);

  const body = await response.json();
  expect(body.id).toBeTruthy();
  expect(body.status).toBe('PAID');
  expect(body.total).toBe(60);
});

test('empty customer id returns 400', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: { customerId: '', quantity: 1, unitPrice: 10 },
  });

  expect(response.status()).toBe(400);
  expect(await response.text()).toContain('Customer id is required');
});

test('unknown order id returns 404', async ({ request }) => {
  const response = await request.get('/api/orders/does-not-exist');
  expect(response.status()).toBe(404);
});

test('order total includes the 10% discount above 100', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: { customerId: 'C', quantity: 3, unitPrice: 50 },
  });

  expect(response.status()).toBe(201);

  const body = await response.json();
  expect(body.total).toBeCloseTo(135, 2);
});

test('created order can be read back by id', async ({ request }) => {
  const createResponse = await request.post('/api/orders', {
    data: { customerId: 'C-3', quantity: 2, unitPrice: 30 },
  });
  const created = await createResponse.json();

  const getResponse = await request.get(`/api/orders/${created.id}`);

  expect(getResponse.status()).toBe(200);

  const fetched = await getResponse.json();
  expect(fetched.id).toBe(created.id);
  expect(fetched.customerId).toBe('C-3');
  expect(fetched.total).toBe(60);
});

test('quantity of zero returns 400', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: { customerId: 'C', quantity: 0, unitPrice: 10 },
  });

  expect(response.status()).toBe(400);
});

test('202310652 - order keeps the customer id I sent', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: { customerId: '202310652', quantity: 1, unitPrice: 20 },
  });

  expect(response.status()).toBe(201);

  const body = await response.json();
  expect(body.customerId).toBe('202310652');
  expect(body.status).toBe('PAID');
  expect(body.total).toBe(20);
});
