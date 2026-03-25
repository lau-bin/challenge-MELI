INSERT INTO st_currency (code, name)
VALUES ('USD', 'US Dollar');
INSERT INTO st_currency (code, name)
VALUES ('EUR', 'Euro');
INSERT INTO st_currency (code, name)
VALUES ('ARS', 'Argentine Peso');
INSERT INTO st_currency (code, name)
VALUES ('GBP', 'British Pound');
INSERT INTO st_currency (code, name)
VALUES ('JPY', 'Japanese Yen');
INSERT INTO st_currency (code, name)
VALUES ('CNY', 'Chinese Yuan');
INSERT INTO st_currency (code, name)
VALUES ('BRL', 'Brazilian Real');
INSERT INTO st_currency (code, name)
VALUES ('CLP', 'Chilean Peso');
INSERT INTO st_currency (code, name)
VALUES ('MXN', 'Mexican Peso');
INSERT INTO st_currency (code, name)
VALUES ('CAD', 'Canadian Dollar');


INSERT INTO brand (code, name)
VALUES ('NVIDIA', 'NVIDIA');
INSERT INTO brand (code, name)
VALUES ('AMD', 'Advanced Micro Devices');
INSERT INTO brand (code, name)
VALUES ('INTEL', 'Intel Corporation');
INSERT INTO brand (code, name)
VALUES ('ASUS', 'ASUS');
INSERT INTO brand (code, name)
VALUES ('MSI', 'MSI');
INSERT INTO brand (code, name)
VALUES ('GIGABYTE', 'Gigabyte Technology');
INSERT INTO brand (code, name)
VALUES ('ZOTAC', 'ZOTAC');
INSERT INTO brand (code, name)
VALUES ('EVGA', 'EVGA');
INSERT INTO brand (code, name)
VALUES ('SAPPHIRE', 'Sapphire Technology');
INSERT INTO brand (code, name)
VALUES ('POWER_COLOR', 'PowerColor');

INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (1, 'VRAM', 'Video Memory', 'GB', true);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (2, 'BOOST_CLOCK', 'Boost Clock', 'MHz', true);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (3, 'TDP', 'Power Consumption', 'W', true);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (4, 'RAY_TRACING', 'Ray Tracing', '', false);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (5, 'DLSS', 'DLSS Support', '', false);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (6, 'CUDA_CORES', 'CUDA Cores', '', true);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (7, 'BUS_WIDTH', 'Memory Bus Width', 'bit', true);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (8, 'HDMI_PORTS', 'HDMI Ports', '', true);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (9, 'DISPLAYPORTS', 'DisplayPort Ports', '', true);
INSERT INTO attribute_definition (id, code, name, unit, comparable)
VALUES (10, 'CHIPSET', 'Chipset Family', '', false);
