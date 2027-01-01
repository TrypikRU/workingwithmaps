import 'package:material_ui/material_ui.dart';

import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'app/app.dart';
import 'core/sync/sync_lifecycle.dart';
import 'features/tracking/presentation/tracking_lifecycle.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(
    const ProviderScope(
      child: SyncLifecycle(
        child: TrackingLifecycle(child: FieldInspectorApp()),
      ),
    ),
  );
}
