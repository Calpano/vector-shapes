package com.calpano.vectorshapes.layers;

import com.calpano.vectorshapes.api.Bounds;
import com.calpano.vectorshapes.api.Point;
import com.calpano.vectorshapes.api.Transform;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ViewMixerTest {

    private static Layer layer(String id, double x, double y) {
        return new Layer(id, Transform.NONE.translate(x, y), new BoxContent(10, 20, id));
    }

    private static LayeredView view(Layer... layers) {
        return LayeredView.of(List.of(layers));
    }

    @Test
    void mixesTransformOpacityAndSize() {
        Layer a = layer("x", 0, 0);
        Layer b = new Layer("x", Transform.NONE.translate(100, 40), new BoxContent(30, 20, "other")).withOpacity(0.5);
        Layer mixed = ViewMixer.mix(view(a), view(b), 0.25).layer("x");
        assertThat(mixed.transform()).isEqualTo(Transform.NONE.translate(25, 10));
        assertThat(mixed.opacity()).isEqualTo(0.875);
        assertThat(mixed.content()).isEqualTo(new BoxContent(15, 20, "x"));
        assertThat(mixed.bounds()).isEqualTo(Bounds.of(25, 10, 15, 20));
    }

    @Test
    void whatIsTheSameStaysTheSameInstance() {
        Layer same = layer("same", 1, 2);
        Layer equal = layer("equal", 3, 4);
        LayeredView base = view(same, equal, layer("moved", 0, 0));
        LayeredView mixed = ViewMixer.mix(base, view(same, layer("equal", 3, 4), layer("moved", 9, 9)), 0.5);
        assertThat(mixed.layer("same")).isSameInstanceAs(same);
        assertThat(mixed.layer("equal")).isSameInstanceAs(equal);
        assertThat(mixed.layer("moved").transform()).isEqualTo(Transform.NONE.translate(4.5, 4.5));
        assertThat(ViewMixer.mix(base, base.map(l -> l), 0.5)).isSameInstanceAs(base);
        assertThat(ViewMixer.mix(base, view(), 0)).isSameInstanceAs(base);
    }

    @Test
    void otherKindsOfContentComeFromTheBase() {
        ILayerContent nothing = new ILayerContent() {
            @Override
            public ILayerContent mix(ILayerContent other, double t) {
                return this;
            }

            @Override
            public Bounds bounds(com.calpano.vectorshapes.api.Affine affine) {
                return Bounds.EMPTY;
            }
        };
        Layer a = layer("x", 0, 0);
        Layer b = layer("x", 10, 0).withContent(nothing);
        assertThat(a.mix(b, 0.9).content()).isSameInstanceAs(a.content());
        assertThat(b.mix(a, 0.9).content()).isSameInstanceAs(nothing);
        assertThat(a.mix(b, 0.9).transform()).isEqualTo(Transform.NONE.translate(9, 0));
    }

    @Test
    void fadesWhatIsOnlyInOne() {
        LayeredView with = view(layer("x", 0, 0).withOpacity(0.5));
        assertThat(ViewMixer.mix(with, view(), 0.5).layer("x").opacity()).isEqualTo(0.25);
        assertThat(ViewMixer.mix(view(), with, 0.5).layer("x").opacity()).isEqualTo(0.25);
        assertThat(ViewMixer.mix(with, view(), 1).layer("x")).isNull();
        assertThat(ViewMixer.mix(view(), with, 1).layer("x")).isSameInstanceAs(with.layer("x"));
    }

    @Test
    void weightsOfThree() {
        List<LayeredView> views = List.of(view(layer("x", 0, 0)), view(layer("x", 100, 0)), view(layer("x", 0, 100)));
        Point p = Point.ZERO.through(ViewMixer.mix(views, new double[]{0.2, 0.3, 0.5}).layer("x").affine());
        assertThat(p.distance(new Point(30, 50))).isLessThan(1e-9);
        assertThat(ViewMixer.mix(views, new double[]{0, 1, 0})).isSameInstanceAs(views.get(1));
        assertThrows(IllegalArgumentException.class, () -> ViewMixer.mix(views, new double[]{1}));
        assertThrows(IllegalArgumentException.class, () -> ViewMixer.mix(List.of(), new double[0]));
    }

    private static LayeredView parent(boolean hasChild, boolean isWhole) {
        Layer parent = layer("parent", 100, 0);
        return hasChild ? view(parent, layer("child", 300, 40).withEmerge(new Emerge("parent", isWhole))) : view(parent);
    }

    /** In both directions, whichever is the base. */
    @Test
    void emergesFromAnother() {
        for (LayeredView mixed : List.of(ViewMixer.mix(parent(false, false), parent(true, false), 0.25),
                ViewMixer.mix(parent(true, false), parent(false, false), 0.75))) {
            Layer child = mixed.layer("child");
            assertThat(Point.ZERO.through(child.affine())).isEqualTo(new Point(150, 10));
            assertThat(child.affine().a()).isWithin(1e-9).of(0.25);
            assertThat(child.opacity()).isWithin(1e-9).of(0.25);
        }
        Layer whole = ViewMixer.mix(parent(false, true), parent(true, true), 0.25).layer("child");
        assertThat(whole.transform()).isEqualTo(Transform.NONE.translate(150, 10));
        assertThat(whole.opacity()).isEqualTo(1.0);
        Layer faded = ViewMixer.mix(view(), parent(true, false), 0.25).layer("child");
        assertThat(faded.transform()).isEqualTo(Transform.NONE.translate(300, 40));
        assertThat(faded.opacity()).isEqualTo(0.25);
    }

    @Test
    void operationsOnViews() {
        Layer inner = layer("in", 50, 0).withId("in", "out").withStacking(List.of(0, 0));
        LayeredView view = view(layer("out", 0, 0), inner, layer("z", 5, 5));
        assertThat(view.ids()).containsExactly("out", "in", "z").inOrder();
        assertThat(view.isWithin("in", "out")).isTrue();
        assertThat(view.isWithin("out", "in")).isFalse();
        assertThat(view.bounds("out")).isEqualTo(new Bounds(0, 0, 60, 20));
        assertThat(view.bounds("gone").isEmpty()).isTrue();
        assertThat(view.only("out").ids()).containsExactly("out", "in").inOrder();
        assertThat(view.without("out").ids()).containsExactly("z");
        assertThat(view.without("gone")).isSameInstanceAs(view);
        LayeredView copy = view.only("in").renamed("copy-");
        assertThat(copy.layer("copy-in").parentId()).isEqualTo("out");
        assertThat(view.renamed("copy-").layer("copy-in").parentId()).isEqualTo("copy-out");
        assertThat(view.plus(copy).ids()).containsExactly("out", "in", "z", "copy-in").inOrder();
        assertThat(view.with(List.of(layer("in", 7, 7))).layer("in").transform()).isEqualTo(Transform.NONE.translate(7, 7));
        assertThrows(IllegalArgumentException.class, () -> view(inner, inner));
        assertThrows(IllegalArgumentException.class, () -> view.map(l -> l.withId("one", null)));
    }

    /** As when a tree is turned: a is in b in one picture, and b in a in the other. */
    @Test
    void layersInEachOther() {
        Layer a = layer("a", 0, 0);
        Layer b = layer("b", 0, 0);
        LayeredView one = view(a.withId("a", "b"), layer("c", 0, 0));
        LayeredView other = view(b.withId("b", "a"), layer("c", 0, 0));
        LayeredView mixed = ViewMixer.mix(one, other, 0.5);
        assertThat(mixed.isWithin("a", "b")).isTrue();
        assertThat(mixed.isWithin("b", "a")).isTrue();
        assertThat(mixed.isWithin("a", "c")).isFalse();
        assertThat(mixed.without("c").ids()).containsExactly("a", "b");
    }

    @Test
    void paintOrder() {
        LayeredView view = view(layer("a", 0, 0), layer("behind", 0, 0).withStacking(List.of(0, -1)),
                layer("inside", 0, 0).withStacking(List.of(0, 0)), layer("top", 0, 0).withStacking(List.of(2)),
                layer("b", 0, 0), layer("dragged", 0, 0).raised(1));
        assertThat(view.paintOrder()).containsExactly("behind", "a", "b", "inside", "dragged", "top").inOrder();
    }

    @Test
    void movedAndAnchored() {
        Layer layer = new Layer("x", Transform.NONE.rotate(90), new BoxContent(10, 20, null));
        assertThat(Point.ZERO.through(layer.moved(new Point(3, 4)).affine())).isEqualTo(new Point(3, 4));
        assertThat(layer.withAnchor(new Point(1, 1)).mix(layer.moved(new Point(2, 0)), 0.5).anchor()).isEqualTo(new Point(1, 1));
        assertThat(layer.faded(1)).isSameInstanceAs(layer);
    }

    /** One of many is moved: all others stay the same instances. */
    @Test
    void manyLayers() {
        List<Layer> layers = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            layers.add(layer("card" + i, i % 70, i / 70));
        }
        LayeredView base = LayeredView.of(layers);
        LayeredView mixed = ViewMixer.mix(base, base.with(List.of(layer("card7", 500, 500))), 0.5);
        int same = 0;
        for (Layer layer : layers) {
            same += mixed.layer(layer.id()) == layer ? 1 : 0;
        }
        assertThat(same).isEqualTo(4999);
        assertThat(mixed.ids()).isEqualTo(base.ids());
    }
}
