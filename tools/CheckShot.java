import dev.mitowlock.client.vfx.Effects;

class CheckShot {
    public static void main(String[] args) {
        var shot = Effects.get(0, 0);
        if (!shot.name().equals("Direct Shot") || shot.variants().size() < 2) {
            throw new AssertionError("Changed the first effect ID or removed a variant");
        }
        int samples = 0;
        for (int start : new int[]{0, 5, 154, 3464}) {
            for (int duration : new int[]{1, 12, 30, 60, 600}) {
                int length = 16 * duration;
                for (int sample = -16; sample <= length * 3; sample++) {
                    float time = start + sample / 16f;
                    float expected = sample < 0 ? -1f : (sample % length) / (float) length;
                    if (Effects.phase(time, start, duration, true) != expected ||
                        Effects.phase(time, start, duration, false) != (sample >= length ? -1f : expected)) {
                        throw new AssertionError("start=" + start + ", duration=" + duration + ", time=" + time);
                    }
                    samples++;
                }
            }
        }
        System.out.println(samples + " phase samples OK");
    }
}
