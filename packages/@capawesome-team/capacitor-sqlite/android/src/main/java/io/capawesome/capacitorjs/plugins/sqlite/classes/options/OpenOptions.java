package io.capawesome.capacitorjs.plugins.sqlite.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.PluginCall;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class OpenOptions {

    @Nullable
    private final String encryptionKey;

    private final boolean readOnly;

    @Nullable
    private final String path;

    @Nullable
    private final List<UpgradeStatement> upgradeStatements;

    @Nullable
    private final Integer version;

    public OpenOptions(@NonNull PluginCall call) throws Exception {
        this.encryptionKey = call.getString("encryptionKey");
        this.readOnly = call.getBoolean("readOnly", false);
        this.path = getPathFromCall(call);
        this.upgradeStatements = OpenOptions.getUpgradeStatementsFromCall(call);
        this.version = getVersionFromCall(call, this.upgradeStatements);
    }

    @Nullable
    public String getEncryptionKey() {
        return encryptionKey;
    }

    public boolean getReadOnly() {
        return readOnly;
    }

    @Nullable
    public String getPath() {
        return path;
    }

    @Nullable
    public List<UpgradeStatement> getUpgradeStatements() {
        return upgradeStatements;
    }

    @Nullable
    public Integer getVersion() {
        return version;
    }

    private String getPathFromCall(@NonNull PluginCall call) {
        String path = call.getString("path");
        if (path == null || path.isEmpty()) {
            // If no path is provided, return null
            return null;
        }
        if (path.contains("file://")) {
            // If the path is a file URI, we need to remove the "file://" prefix
            path = path.replace("file://", "");
        }
        return path;
    }

    @Nullable
    private static List<UpgradeStatement> getUpgradeStatementsFromCall(@NonNull PluginCall call) throws Exception {
        JSArray upgradeStatements = call.getArray("upgradeStatements");
        if (upgradeStatements == null) {
            return null;
        }
        List<JSONObject> upgradeStatementsList = upgradeStatements.toList();

        ArrayList<UpgradeStatement> mappedUpgradeStatements = new ArrayList<>();
        for (JSONObject upgradeStatement : upgradeStatementsList) {
            int version = upgradeStatement.getInt("version");
            JSONArray statements = upgradeStatement.getJSONArray("statements");
            List<String> statementsList = new ArrayList<>();
            for (int i = 0; i < statements.length(); i++) {
                statementsList.add((String) statements.get(i));
            }
            mappedUpgradeStatements.add(new UpgradeStatement(version, statementsList));
        }
        // Sort the upgrade statements by version
        Collections.sort(mappedUpgradeStatements, (u1, u2) -> Integer.compare(u1.getVersion(), u2.getVersion()));
        return mappedUpgradeStatements;
    }

    @Nullable
    private Integer getVersionFromCall(@NonNull PluginCall call, @Nullable List<UpgradeStatement> upgradeStatements) {
        Integer version = call.getInt("version");
        if (version != null) {
            return version;
        }

        if (upgradeStatements != null) {
            int highestSchemaVersion = 1;
            for (UpgradeStatement upgradeStatement : upgradeStatements) {
                if (upgradeStatement.getVersion() > highestSchemaVersion) {
                    highestSchemaVersion = upgradeStatement.getVersion();
                }
            }
            return highestSchemaVersion;
        }

        return null;
    }

    public static class UpgradeStatement {

        private final int version;
        private final List<String> statements;

        public UpgradeStatement(int version, List<String> statements) {
            this.version = version;
            this.statements = statements;
        }

        public int getVersion() {
            return version;
        }

        public List<String> getStatements() {
            return statements;
        }
    }
}
