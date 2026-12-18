package !{{%% PACKAGE_ID %%}}!;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.widget.Toast;

import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    private LinearLayout pageMain;
    private LinearLayout pageDescription;

    private Button btnDescription;
    private Button btnStartKiosk;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pageMain = (LinearLayout) findViewById(R.id.page_main);
        pageDescription = (LinearLayout) findViewById(R.id.page_description);

        btnDescription = (Button) findViewById(R.id.btn_description);
        btnStartKiosk = (Button) findViewById(R.id.btn_startkiosk);
        btnBack = (Button) findViewById(R.id.btn_back);

        btnDescription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDescriptionPage();
            }
        });

        btnStartKiosk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startKiosk();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMainPage();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (false) {
            hidePage();
            startKiosk();
        } else {
            showMainPage();
        }
    }

    private void showMainPage() {
        pageMain.setVisibility(View.VISIBLE);
        pageDescription.setVisibility(View.GONE);
    }

    private void showDescriptionPage() {
        pageMain.setVisibility(View.GONE);
        pageDescription.setVisibility(View.VISIBLE);
    }

    private void hidePage() {
        pageMain.setVisibility(View.GONE);
        pageDescription.setVisibility(View.GONE);
    }

    private void launchKioskApp(String packageName) {
        PackageManager pm = getPackageManager();
        Intent launchIntent = pm.getLaunchIntentForPackage(packageName);

        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launchIntent);
        } else {
            Toast.makeText(this, "Application not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void startKiosk() {
        launchKioskApp("com.android.settings");
    }
}