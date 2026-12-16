const { test } = require('node:test');
const assert = require('node:assert');
const fs = require('node:fs');
const path = require('node:path');

const target = path.join(__dirname, '../../../target');
require(path.join(target, 'js/showcase.js'));

test('JavaScript writes the same as the JVM', () => {
  assert.equal(globalThis.showcase(), fs.readFileSync(path.join(target, 'showcase-jvm.txt'), 'utf8'));
});
