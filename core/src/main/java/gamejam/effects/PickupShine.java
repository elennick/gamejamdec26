package gamejam.effects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.GdxRuntimeException;

public final class PickupShine implements Disposable {
    private final ShaderProgram shader;

    public PickupShine() {
        shader = new ShaderProgram(
            "attribute vec4 a_position;\n"
                + "attribute vec2 a_texCoord0;\n"
                + "uniform mat4 u_projTrans;\n"
                + "varying vec2 v_texCoords;\n"
                + "void main() {\n"
                + "    v_texCoords = a_texCoord0;\n"
                + "    gl_Position = u_projTrans * a_position;\n"
                + "}\n",
            "#ifdef GL_ES\n"
                + "precision mediump float;\n"
                + "#endif\n"
                + "uniform sampler2D u_texture;\n"
                + "uniform vec4 u_region;\n"
                + "uniform float u_progress;\n"
                + "varying vec2 v_texCoords;\n"
                + "void main() {\n"
                + "    vec4 texel = texture2D(u_texture, v_texCoords);\n"
                + "    vec2 local = (v_texCoords - u_region.xy) / u_region.zw;\n"
                + "    float diagonal = 1.0 - local.x + local.y;\n"
                + "    float distance = abs(diagonal - mix(-0.22, 2.22, u_progress));\n"
                + "    float shine = 1.0 - smoothstep(0.04, 0.22, distance);\n"
                + "    gl_FragColor = vec4(mix(texel.rgb, vec3(1.0), shine), texel.a);\n"
                + "}\n"
        );
        if (!shader.isCompiled()) {
            String log = shader.getLog();
            shader.dispose();
            throw new GdxRuntimeException("Could not compile the pickup shine shader: " + log);
        }
    }

    public void begin(SpriteBatch batch, TextureRegion region, float progress) {
        batch.setShader(shader);
        shader.setUniformf("u_region", region.getU(), region.getV(),
            region.getU2() - region.getU(), region.getV2() - region.getV());
        shader.setUniformf("u_progress", progress);
    }

    @Override
    public void dispose() {
        shader.dispose();
    }
}
