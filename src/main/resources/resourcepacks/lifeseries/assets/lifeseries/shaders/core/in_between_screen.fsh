//? if <= 26.2 {
//#version 150
//#define LS_LOC(n)
//?} else {
#version 330
#extension GL_ARB_separate_shader_objects : require
#define LS_LOC(n) layout(location = n)
//?}

uniform sampler2D Sampler0;

LS_LOC(0) in vec2 screenUv;
LS_LOC(1) in vec2 extra;
LS_LOC(2) in vec4 params;

LS_LOC(0) out vec4 fragColor;

const int LS_BLUR_SAMPLES = 12;
const float LS_RIPPLE_PERIOD = 0.455;
const float LS_RIPPLE_SCALE = 0.085;
const float LS_RIPPLE_POWER = 0.7;
const float LS_RIPPLE_START = 0.002;
const float LS_RIPPLE_END = 0.0035;
const vec3 LS_WASH = vec3(0.80, 0.78, 0.83);
const vec2 LS_LIGHT = vec2(-0.33, 0.94);
const float LS_LIGHT_STEP = 0.035;
const int LS_GLASS_SAMPLES = 16;
const float LS_GLASS_DISPERSION = 0.035;
const float LS_GLASS_BLUR = 0.004;
const int LS_SUN_SAMPLES = 32;
const float LS_SUN_BLUR = 0.018;
const float LS_ABILITY_MODE = 100.0;
const int LS_SHAKE_SAMPLES = 10;
const float LS_SHAKE_SHIFT = 0.03;

float lsHash(vec2 p) {
    uvec2 q = uvec2(ivec2(p)) * uvec2(1597334673u, 3812015801u);
    uint n = (q.x ^ q.y) * 1597334673u;
    return float(n >> 8) / 16777216.0;
}

float lsNoise(vec2 p) {
    vec2 cell = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = lsHash(cell);
    float b = lsHash(cell + vec2(1.0, 0.0));
    float c = lsHash(cell + vec2(0.0, 1.0));
    float d = lsHash(cell + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float lsFbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 4; i++) {
        value += amplitude * lsNoise(p);
        p = mat2(1.6, 1.2, -1.2, 1.6) * p + vec2(3.1, 1.7);
        amplitude *= 0.5;
    }
    return value / 0.9375;
}

vec2 lsCentered(vec2 uv, float aspect) {
    return vec2((uv.x - 0.5) * aspect, uv.y - 0.5);
}

float lsRadius(vec2 centerd, float aspect) {
    return length(centerd) / (0.5 * length(vec2(aspect, 1.0)));
}

vec3 lsScene(vec2 uv, float blur, float zoomBlur) {
    if (blur <= 0.001) {
        return texture(Sampler0, uv).rgb;
    }
    vec2 offset = uv - 0.5;
    float zoom = 1.0 / (1.0 + 0.5 * zoomBlur);
    float spread = 0.1 * blur;
    float split = 0.015 * blur;
    float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    vec3 sum = vec3(0.0);
    for (int i = 0; i < LS_BLUR_SAMPLES; i++) {
        float scale = zoom * (1.0 - spread * (float(i) + jitter) / float(LS_BLUR_SAMPLES));
        sum.r += texture(Sampler0, 0.5 + offset * scale * (1.0 + split)).r;
        sum.g += texture(Sampler0, 0.5 + offset * scale).g;
        sum.b += texture(Sampler0, 0.5 + offset * scale * (1.0 - split)).b;
    }
    return sum / float(LS_BLUR_SAMPLES);
}

vec2 lsRipple(vec2 uv, float progress, float time, float aspect) {
    vec2 centerd = lsCentered(uv, aspect);
    float radius = lsRadius(centerd, aspect);
    if (radius < 1.0e-4) return uv;
    float phase = 6.2831853 * (pow(radius / LS_RIPPLE_SCALE, LS_RIPPLE_POWER) - time / LS_RIPPLE_PERIOD);
    float push = mix(LS_RIPPLE_START, LS_RIPPLE_END, progress) * smoothstep(0.0, 0.1, progress) * smoothstep(0.0, 0.06, radius);
    centerd *= 1.0 - push * sin(phase) / radius;
    return clamp(vec2(centerd.x / aspect + 0.5, centerd.y + 0.5), vec2(0.001), vec2(0.999));
}

float lsCloudDensity(vec2 uv, float progress, float time, float aspect) {
    vec2 centerd = lsCentered(uv, aspect);
    float radius = lsRadius(centerd, aspect);
    float angle = 0.35 * progress * (1.0 - radius) + 0.02 * time;
    vec2 q = mat2(cos(angle), sin(angle), -sin(angle), cos(angle)) * centerd * (2.0 + 0.7 * progress) + vec2(-0.06, 0.04) * time + vec2(3.7, 2.59);
    float front = 1.35 - 1.7 * pow(clamp(progress / 0.98, 0.0, 1.0), 1.5);
    return (radius - front + (lsFbm(q) - 0.5) * 0.6) / 0.28;
}

vec3 lsSwallowSmoke(vec3 scene, vec2 uv, float progress, float time, float aspect) {
    scene = mix(scene, LS_WASH, 0.55 * smoothstep(0.45, 1.0, progress));
    float density = lsCloudDensity(uv, progress, time, aspect);
    float ahead = lsCloudDensity(uv + LS_LIGHT * LS_LIGHT_STEP * vec2(1.0 / aspect, 1.0), progress, time, aspect);
    float lit = clamp(0.62 - 1.6 * (ahead - density) + 0.2 * smoothstep(0.5, 2.5, density), 0.0, 1.0);
    float white = smoothstep(0.2, 0.8, progress);
    vec3 shadow = mix(vec3(0.24, 0.24, 0.28), vec3(0.52, 0.52, 0.57), white);
    vec3 light = mix(vec3(0.56, 0.56, 0.60), vec3(1.0), white);
    float whiten = smoothstep(0.65, 1.0, progress);
    vec3 color = mix(mix(shadow, light, mix(lit, 1.0, whiten)), vec3(1.0), whiten * 0.7);
    return mix(scene, color, smoothstep(0.0, 1.0, density));
}

vec3 lsGlass(vec2 uv, vec3 clear, float strength, float time, float aspect) {
    vec2 centerd = lsCentered(uv, aspect);
    float radius = lsRadius(centerd, aspect);
    float wobble = lsFbm(centerd * 2.0 + vec2(0.13, -0.07) * time) - 0.5;
    float mask = smoothstep(0.3, 0.8, radius + wobble * 0.3) * strength;
    if (mask <= 0.001) return clear;

    vec2 p = centerd * 2.2;
    vec2 flow = vec2(lsFbm(p + vec2(0.0, 0.3 * time)), lsFbm(p + vec2(5.2, 1.3) - vec2(0.25 * time, 0.0))) - 0.5;
    vec2 outward = normalize(centerd + 1.0e-4);
    vec2 warp = flow * 0.19 * mask;
    vec2 disperse = (normalize(flow + 1.0e-4) + outward) * LS_GLASS_DISPERSION * mask;
    vec2 toUv = vec2(1.0 / aspect, 1.0);

    float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    vec3 sum = vec3(0.0);
    vec3 weight = vec3(0.0);
    for (int i = 0; i < LS_GLASS_SAMPLES; i++) {
        float t = (float(i) + jitter) / float(LS_GLASS_SAMPLES);
        vec3 w = max(vec3(0.0), 1.0 - abs(t - vec3(0.15, 0.5, 0.85)) * 3.5);
        float angle = (float(i) + jitter) * 2.3999632;
        vec2 blur = vec2(cos(angle), sin(angle)) * LS_GLASS_BLUR * mask;
        vec2 offset = (warp + disperse * (t - 0.5) * 2.0 + blur) * toUv;
        sum += texture(Sampler0, clamp(uv + offset, vec2(0.001), vec2(0.999))).rgb * w;
        weight += w;
    }
    vec3 color = sum / weight;
    color = mix(color, color * 0.92 + 0.08, mask * 0.3);
    return mix(clear, color, smoothstep(0.0, 0.2, mask));
}

vec3 lsSunEffect(vec2 uv, float white, float strength, float blur, float sunHeight, float aspect) {
    vec2 centerd = lsCentered(uv, aspect);
    float radius = lsRadius(centerd, aspect);
    float spread = LS_SUN_BLUR * max(blur, strength * smoothstep(0.35, 1.0, radius));
    vec3 color = vec3(0.0);
    for (int i = 0; i < LS_SUN_SAMPLES; i++) {
        float angle = float(i) * 2.3999632;
        vec2 offset = vec2(cos(angle) / aspect, sin(angle)) * spread * sqrt(float(i) / float(LS_SUN_SAMPLES));
        color += texture(Sampler0, clamp(uv + offset, vec2(0.001), vec2(0.999))).rgb;
    }
    color /= float(LS_SUN_SAMPLES);
    float sky = smoothstep(0.55, 0.9, color.b);
    float sunDistance = length(centerd - vec2(0.0, sunHeight));
    float glow = 1.0 - smoothstep(0.5, 0.75, sunDistance) + 0.25 * (1.0 - smoothstep(0.6, 1.5, sunDistance));
    color = mix(color, dot(color, vec3(0.299, 0.587, 0.114)) * vec3(1.54, 1.33, 0.93), 0.4 * strength);
    color = mix(color, vec3(1.0), clamp(glow, 0.0, 1.0) * mix(0.15, 1.0, sky) * strength);
    return mix(color, vec3(1.0 - 0.72 * smoothstep(0.42, 0.92, radius)), white);
}

vec3 lsShake(vec2 uv, float shake) {
    float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    vec3 sum = vec3(0.0);
    for (int i = 0; i < LS_SHAKE_SAMPLES; i++) {
        float t = (float(i) + jitter) / float(LS_SHAKE_SAMPLES);
        sum += texture(Sampler0, clamp(uv + vec2(shake * LS_SHAKE_SHIFT * mix(0.3, 1.0, t), 0.0), vec2(0.001), vec2(0.999))).rgb;
    }
    return sum / float(LS_SHAKE_SAMPLES);
}

void main() {
    if (extra.y < 0.0) {
        fragColor = vec4(lsSunEffect(screenUv, params.r, params.g, params.b, extra.x, -extra.y), 1.0);
        return;
    }
    bool ability = extra.y >= LS_ABILITY_MODE;
    float blur = ability ? 0.0 : params.g;
    float dashBlur = params.r;
    float swallow = ability ? 0.0 : params.b;
    float glass = 1.0 - params.a;
    float discombobulated = ability ? params.g : 0.0;
    float time = extra.x;
    float aspect = max(extra.y - (ability ? LS_ABILITY_MODE : 0.0), 0.01);

    vec3 color = discombobulated > 0.0 && dashBlur <= 0.001 ? lsShake(screenUv, (params.b * 2.0 - 1.0) * discombobulated) : lsScene(swallow > 0.0 ? lsRipple(screenUv, swallow, time, aspect) : screenUv, max(blur, dashBlur), blur);
    if (swallow > 0.0) {
        color = lsSwallowSmoke(color, screenUv, swallow, time, aspect);
    }
    else if (glass > 0.002) {
        color = lsGlass(screenUv, color, glass, time, aspect);
    }
    color = mix(color, vec3(dot(color, vec3(0.299, 0.587, 0.114))), 0.5 * discombobulated);
    fragColor = vec4(color, 1.0);
}
