/** The JavaScript entry: publishes the showcase as globalThis.showcase. The name is quoted, so that Closure keeps it. */
goog.module('vectorshapes.entry');

const Showcase = goog.require('vectorshapes.Showcase');

globalThis['showcase'] = () => Showcase.render();
