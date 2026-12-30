# DespensaCX R8 / ProGuard keep rules

# Keep Gson backup container models and Room entities serialized/deserialized by Gson
# (BackupHelper and ZipBackupHelper rely on field names for JSON compatibility)
-keep class com.example.despensacx.data.BackupHelper$BackupContainer {
    <fields>;
    <init>(...);
}
-keep class com.example.despensacx.utils.ZipBackupHelper$BackupContainer {
    <fields>;
    <init>(...);
}
-keep class com.example.despensacx.data.ListaEntity {
    <fields>;
    <init>(...);
}
-keep class com.example.despensacx.data.TiendaEntity {
    <fields>;
    <init>(...);
}
-keep class com.example.despensacx.data.ProductoEntity {
    <fields>;
    <init>(...);
}
-keep class com.example.despensacx.data.CatalogoProducto {
    <fields>;
    <init>(...);
}
-keep class com.example.despensacx.data.TicketFotoEntity {
    <fields>;
    <init>(...);
}
-keep class com.example.despensacx.data.MembresiaEntity {
    <fields>;
    <init>(...);
}

# Preserve generic type signatures needed by Gson reflection
-keepattributes Signature
