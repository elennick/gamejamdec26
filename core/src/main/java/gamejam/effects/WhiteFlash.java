package gamejam.effects;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.GdxRuntimeException;

public final class WhiteFlash {
    private WhiteFlash() {}

    public static ShaderProgram createShader() {
        ShaderProgram shader = new ShaderProgram(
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
                + "varying vec2 v_texCoords;\n"
                + "void main() {\n"
                + "    float alpha = texture2D(u_texture, v_texCoords).a;\n"
                + "    gl_FragColor = vec4(1.0, 1.0, 1.0, alpha);\n"
                + "}\n"
        );
        if (!shader.isCompiled()) {
            String log = shader.getLog();
            shader.dispose();
            throw new GdxRuntimeException("Could not compile the white hit-flash shader: " + log);
        }
        return shader;
    }
}
