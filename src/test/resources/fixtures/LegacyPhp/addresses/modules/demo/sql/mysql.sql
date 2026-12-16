-- ENGINE=MyISAM
CREATE TABLE demo (title varchar(50) DEFAULT 'ENGINE=MyISAM') ENGINE=MyISAM;
CREATE TABLE demo_second (id int) ENGINE = MyISAM;
INSERT INTO demo VALUES ('# ENGINE=MyISAM');
CREATE TABLE grouped (grp INT, id INT AUTO_INCREMENT, PRIMARY KEY (grp, id)) ENGINE=MyISAM;
CREATE TABLE numbered (`id` INT NOT NULL AUTO_INCREMENT, PRIMARY KEY (`id`)) ENGINE=MyISAM;
CREATE TABLE demo_cat (`cid` int(11), pid MEDIUMINT UNSIGNED, title varchar(255)) ENGINE=InnoDB;
CREATE TABLE demo_codes (cid varchar(20), pid varchar(20), title varchar(255)) ENGINE=InnoDB;
